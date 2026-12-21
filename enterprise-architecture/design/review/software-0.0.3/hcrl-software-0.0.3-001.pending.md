<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect Disposition | Comment |
| --- | --- | --- | --- |
| [DR-1](#dr-1) | Kleio operation registration and trusted facts | Not recorded | Required before reliance |
| [DR-2](#dr-2) | Native evidence, protected delivery and identity | Not recorded | Production paths exercised with controlled deployment facts |
| [DR-3](#dr-3) | Themis and Kybernetes dependencies | Not recorded | No operational clearance |
| [DR-4](#dr-4) | Integrated verification and witnesses | Not recorded | Acceptance withheld |
| [DR-5](#dr-5) | Bounded Minutiae | Not recorded | Event times unresolved |

# HCRL — Kleio implementation and dependencies

**Pending software-0.0.3/001**. This record raises outstanding decisions. No acceptance submission, allocation, Git transition or publication.
Current direction follows [Architecture 1.1.47](../../register/1.1.47/hcrl-1.1.47-001.complete.md),
[Architecture 1.1.46](../../register/1.1.46/hcrl-1.1.46-001.complete.md),
[BL-0015 000.003](../../../backlog/BacklogItem-0015-Kleio-Initial-Implementation.v000.003.md),
[Kleio 000.003](../../../testing/plans/kleio-test-plan.v000.003.md)
and the [resumption Task](../../evidence/software-0.0.3/001/before/ai-agent-tasks/UNRESOLVED-bl-0015-resumption.md).
Architecture acceptance supplies no software acceptance.

The preceding engineering round applied [BL-0015 000.002](../../../backlog/BacklogItem-0015-Kleio-Initial-Implementation.v000.002.md)
and [BL-0014 000.001](../../../backlog/BacklogItem-0014-Kybernetes-Corrections-and-Integrated-Assurance.v000.001.md)
K01/K03 under Architecture [1.1.43](../../register/1.1.43/hcrl-1.1.43-001.complete.md),
[1.1.44](../../register/1.1.44/hcrl-1.1.44-001.complete.md) and
[1.1.45](../../register/1.1.45/hcrl-1.1.45-001.complete.md).
The [restricted predecessor](../../register/software-0.0.2/hcrl-software-0.0.2-001.complete.md#dr-9)
is software/v0.0.2 at e63dc3b31d98bf796a0e14d120bf6b297383980a.
Work began on feature/BL-0015-Kleio-Implementation at e8563a76a6ca10dcd55f17a1534619ad98e5aaf9.
See the [assignment](../../evidence/software-0.0.3/001/before/ai-agent-tasks/UNRESOLVED-bl-0015-completion.md)
and [implementation report](../../evidence/software-0.0.3/001/after/ai-agent-reports/UNRESOLVED-bl-0015-completion.md).

<a id="dr-1"></a>
## DR-1 — Kleio operation registration and trusted facts

**Continuation.** The continuation exercised the same registered invocation at local
Satellites on independent producer and receiving hosts. The ordinary
submission role was denied import and a separately provisioned import role
was denied ordinary submission. Resends use the original purpose. The
live policy fixture seeds eligibility and bootstrap credentials. Migration
of deployed rights and producer assignment provenance remain unproved.

**Earlier engineering record.**

Architecture 1.1.46 DR-1, DR-3 and DR-6 supersede the earlier operation proposal below.
The software dictionary now registers one FORWARD purpose for submission including
retries and one independently enforceable FORWARD context for import. Establishment,
exact comparison and minimal receipt are effects within that interaction. No callable
status enquiry is introduced. Four ACCESS contexts and one disclosure FORWARD context
remain independent. A complete privilege may restrict interaction context. The
controlled policy checks cover inverse grants and legacy scope. Production trusted
invocation, activation and migration controls remain unverified.

**Historical proposal superseded by 1.1.46.** AX-07 and AX-17 apply. Architecture 1.1.43 DR-2 requires governed registration and
[1.1.29 DR-6](../../register/1.1.29/hcrl-1.1.29-001.complete.md#dr-6)
requires explicit function correspondence before reliance. The release dictionary has no Kleio entries.
The predecessor's DR-8.1 authorises Kybernetes entries only. Confirm or amend the proposed
FORWARD for submission and resend, CHANGE for establishment and journal import, ACCESS for
confirmation, reconciliation lookup, status and separately scoped historical operations. Require
independent metadata, Value, reference and disclosure checks. Bind IU-less purpose and operation
to the authenticated host and IU facts to the exact authoritative revision provider. No generic
privilege or automatic grant follows. No reliance while registration and enforcement are unresolved.

<a id="dr-2"></a>
## DR-2 — Native evidence, protected delivery and identity

**Continuation.** Encrypted mandatory custody, cycle scheduling and late receipt correlation
are now composed with the production producer. Both Central instances
use a common startup binding for membership shares, admission, policy
and persistence. The [composed run](../../evidence/software-0.0.3/001/after/verification/revision-003/cluster/composed-2.txt)
confirmed the original persistence time and evidence after producer loss
and promotion. A signed capacity refusal retains the obligation. The
300 MiB trial exceeded preparation time, and the present reassembly
reservation cannot fit that body under default ingress limits. Retain
the throughput, sustained fairness, physical allocation, independent
fencing and exceptional evidence requirements.

**Earlier engineering record.**

Under 1.1.46 the current receipt is signed and digest-bound. Version 3 capture
frames carry separate purpose, ordering and integrity checks. Two restarted
sender JVMs received authenticated results for one committed assertion.
The [synchronous standby witness](../../evidence/software-0.0.3/001/after/verification/revision-003/ha/run.txt)
exercised controlled fencing, promotion, replay and conflict. Deployment and
integrated HA controls remain open. Separate protected enforcement references
are committed with Context and checked on reconstruction. Earlier observations follow.

The [independent review](../../evidence/software-0.0.3/001/after/ai-agent-reports/UNRESOLVED-bl-0015-independent-review.md)
found an invalid empty detail confirmed as durable. Preserve Calliope's empty value and withhold
local inline confirmation under AX-03/08. A positive alternative requires an approved representation.
The owner now checks child insertion, reconstructs before commit and binds verified history or local
Value. A signed exchange with separate role keys checks the request digest and original route.
Controlled evidence does not establish production assignment, attribution, retention or recovery.
Keep Context .04's nonzero position and .07's alternate valid edition as applicability issues.
No synthetic native detail or unapproved vocabulary edition has been introduced.

The in-process Agent applies the six overloads, priority and inclusive threshold.
Protected dispatch checks the operation binding and releases individually verified
receipts. Owner SQL and R5 tests cover substituted Values, partial writes, duplicate
writers and direct mutation denial. Controlled historical reads require a separately
committed access entry. Reference retention depends on an independent owner.
Production assignment, HA, reliable producer retry and deployed disclosure are open.
See [module guidance](../../../../kleio/README.md).

<a id="dr-3"></a>
## DR-3 — Themis and Kybernetes dependencies

**Continuation.** [Journal recovery](../../evidence/software-0.0.3/001/after/verification/revision-003/bootstrap/import-1.txt)
used independently live import policy and a separate pending repository.
The actual source journal and confirmed original revision were preserved.
This leaves full production credential and assignment continuity open.
Cause evidence is checked for the corresponding function, deployment,
cause and decision epoch. K01/K03 still require distributed proof.
K10 now preserves the exact reason on replay and rejects unproved legacy
reuse. Two receiving processes reconciled a lost notice with a supplied
operation identity. Architecture 1.1.47/001 DR-1 now governs K10.
[Native delivery](../../evidence/software-0.0.3/001/after/verification/revision-003/signal/mesh-1.txt) used separate JVMs, real policy,
a PostgreSQL writer and protected custody. Loss before admission and
receipt loss after commit yielded one attributed global hold at epoch 2
through restart. Controlled assignment, publisher, stimulus and 60 s
validity leave deployed enforcement and profile K outstanding.
Reporting grants no operator authority and implies no pair loss.

**Earlier engineering record.**

The [mandatory port witness](../../evidence/software-0.0.3/001/after/verification/revision-003/port/run.txt)
joined the actual journal and adapter to protected delivery and PostgreSQL
with controlled host facts. The earlier first-call failure remains disclosed
in the run log. The adapter now requires an authenticated remote receipt bound
to purpose and operation. No local result grants eligibility. Python consumes
an explicit temporal profile with bounded admission and endpoint attempts.

Preserve AX-14/15 and all predecessor restrictions. Themis eligibility, journal reconciliation,
K01 resolution through commit, K03 actual restricted host enforcement and K10 handoff remain
required before reliance. A signed result cannot establish clearance or operating permission.
The original Themis occurrence lacks independent original component, operation and capture-time
evidence. Do not upgrade prior journal entries by inference.

Normal repository loading now reserves the original completion observation under
a revision lock. New attributed journal entries preserve the source instance
and capture time inside the authenticated chain. Host composition adds a
Kleio Core dependency at Kybernetes Central and a mandatory port adapter.
No production provider has been registered. Exact authoritative assignments,
production Passport and Role recovery and eligibility after import remain open.
The K01 implementation rechecks original evidence expiry before commit. It does
not establish validity throughout commit or prove a failed standalone handoff.
K03 checks the operation separately. The production host designation, Satellite
authority and independent recovery paths remain open. No broader privilege follows.

<a id="dr-4"></a>
## DR-4 — Integrated verification and witnesses

**Continuation.** [Combined observations](../../evidence/software-0.0.3/001/after/verification/revision-003/solution-counts.txt)
cover 999 reactor and 65 integrated successes with five common cases
across 159 distinct suites. The [continuation guide](../../evidence/software-0.0.3/001/after/verification/revision-003/continuation.md)
and [guardrail review](../../evidence/software-0.0.3/001/after/verification/revision-003/conformance.md)
supersede earlier progress counts. The 325 vectors now have 66 applicable
passes, seven unresolved and 252 unexecuted at required profile. This
includes 21 dispatch-only A passes. The earlier CONTEXT dispositions
remain effective. Python control participation has no established
mandatory capture rule or cross-runtime authoritative recovery observation.
Nine repeatable synthetic deployment inputs are available. Neither
THEMIS-AUDIT-0003 nor LOGGING-SYSTEM-0003 has a maintained operation.
Acceptance of the integrated implementation remains withheld. Retain
each missing gate for explicit treatment before reliance. No deferral
or transfer is assumed.

**Earlier engineering record.**

See the [000.003 vector ledger](../../evidence/software-0.0.3/001/after/verification/revision-003/vectors.csv)
and [run log](../../evidence/software-0.0.3/001/after/development-run-log.md).
The [consolidated report](../../evidence/software-0.0.3/001/after/ai-agent-reports/20261221T042906Z-bl-0015-resumption.md)
covers 990 reactor and 63 integrated passes on 870 selected inputs.
The 325 active vectors include 45 applicable passes, seven unresolved
and 273 unexecuted. The [deployment assessment](../../evidence/software-0.0.3/001/after/verification/revision-003/deployment-assessment.md)
identifies absent participants. No transfer of the deployed 0.0.3 witnesses is authorised.

The Solution Architect corrected CONTEXT .04 for the sole detail at position
zero and .07/.11 for the absence of a second governed edition. Keep both
future subcases when applicable. B0, internal serializer loss, unapproved
edition rejection and valid membership conflict were exercised. Exact replay
after writer exit preserved original establishment. The large-assertion
cluster witness observed lock timeouts and required exact retries. Controlled
Bootstrap recovery connected protected custody to the real eligibility store.
Deployed host composition, aggregate capacity, long-lived recovery and
independent authority remain open. No completed T, K, D, A, X or S claim.

**Prior verification scope.** Apply [Kleio 000.002](../../../testing/plans/kleio-test-plan.md) and the
[System gate](../../../testing/plans/system-test-plan.md#integrated-paradeigma-gate).
The [run log](../../evidence/software-0.0.3/001/after/development-run-log.md) distinguishes
isolated PostgreSQL, validator and protected peer observations from deployed profiles.
Required integrated exceptions remain open for explicit disposition. THEMIS-AUDIT-0003
and LOGGING-SYSTEM-0003 remain due at 0.0.3. No carry to 0.0.4 is assumed.
Preserve K12 and K13 and the maintained 0.0.4 Paradeigma campaign separately.

[Vector ledger](../../evidence/software-0.0.3/001/after/kleio-vector-results.csv)
and [execution evidence](../../evidence/software-0.0.3/001/after/verification/index.md)
separate the tested observations and missing profiles. A Surefire fork timeout
occurred after seven printed Themis successes. The recovery uses the module
Failsafe configuration. The earlier inventories omit extensionless descriptors.
Preserve the omission and the later comparison independently under K13.
The recovery run passed all 63 selected tests, including all 14 Java integration
classes. The 61-project reactor ran 980 tests successfully on the same 914-file
source and resource inventory. The 298 vectors include 40 PASS,
12 UNRESOLVED and 246 UNEXECUTED. No exception or
acceptance is inferred. Production and System gates remain open.

<a id="dr-5"></a>
## DR-5 — Bounded Minutiae

Architecture time limitations were dispositioned separately for 1.1.46/001 and 1.1.47/001 only.
The assignment entry time and prior unresolved event times and filenames require explicit
treatment before closure. Engineering run times are separate observations. The operational
log and working tree are available for inspection. No pre-release archive or provenance
migration is proposed.

The [provenance checker](../../evidence/software-0.0.3/001/after/verification/provenance.json)
reported FAIL for eight prior records without conventional event fields.
Both new records remain UNRESOLVED for original time and prefix. Preserve existing
history and obtain explicit treatment before closure. No acceptance submission
or repository transition follows.
