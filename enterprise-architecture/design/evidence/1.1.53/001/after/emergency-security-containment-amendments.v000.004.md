<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Emergency Security Containment · Architecture 1.1.53/001 · Proposal 000.004

**Review only.** [DR-1 disposition](../before/ai-agent-tasks/unresolved-dr-1-trusted-standing.md) updates [000.001](emergency-security-containment-amendments.v000.001.md). [DR-2 disposition](../before/ai-agent-tasks/unresolved-dr-2-concurrent-release.md) updates [000.002](emergency-security-containment-amendments.v000.002.md). [DR-3 disposition](../before/ai-agent-tasks/unresolved-dr-3-essential-operations.md) updates [000.003](emergency-security-containment-amendments.v000.003.md). [Instruction](../before/ai-agent-tasks/unresolved-containment-proposal.md) · [Published predecessor](../../../../register/1.1.52/hcrl-1.1.52-001.complete.md) · [Decision record](../../../../review/1.1.53/hcrl-1.1.53-001.pending.md).

[DR-7](../../../../review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md#dr-7), the [design notes](../../../../../../docs/scratchpad/Todo-MechaneSecurityContainment-01.md) and [change proposal](../../../paradeigma-0.1.0/001/after/mechane-security-containment-change-proposal.v000.001.md) establish the basis. Preserve [DR-12 supervision](../../../../review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md#dr-12) and [DR-13 passive observation](../../../../review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md#dr-13). Engineering suggestions in the original proposal remain proposals.

## Review scope

The authority split, five states, immediate latch, exclusive Themis release, durable responsibilities and protected inheritance approach are settled. DR-1 through DR-3 are accepted with qualifications.

* **DR-1 · accepted with qualifications** requires explicit replacement continuity and trusted recovery after missing local records. For example, a host dies after local persistence fails during a Central outage. A replacement sees no directive. Deny functional startup until Themis can establish standing for that scope and interval. If the evidence remains insufficient, keep the restriction or UNKNOWN. An empty store never proves that no HALT occurred. The Solution Architect accepts potentially prolonged functional unavailability when trusted standing cannot be established.
* **DR-2 · accepted with qualifications** requires occurrence ordering, concurrent RELEASE handling and bounded confirmation. After a final early release, retain HALTING or HALT_FAILED while cessation or failure is unresolved. Once resolved, reassess outstanding directives before deriving UNRESTRICTED. This permits removal of the addressed restriction without a race to reopen the resource. No universal deadline or automatic restart.
* **DR-3 · accepted with qualifications.** Security containment must remain effective even when the infrastructure responsible for observing, recording or managing that containment is impaired. If the affected component itself supplies control or capture, use only independently authorised paths that remain safe. Otherwise report unavailable or uncertain effects through surviving channels, retain the block and reconcile on recovery. No new audit exemption.

## Accepted DR-2 sequence

| Event | ContainmentState |
| --- | --- |
| HALT H1 received | HALTING |
| RELEASE H1 received during cessation | HALTING |
| HALT H2 received | HALTING |
| Resource cessation confirmed | HALTED |
| RELEASE H2 received and trusted unrestricted standing established | UNRESTRICTED |

Ordinary lifecycle and operational reconciliation subsequently determine functional resumption.

## Proposed canonical text

Insert each block immediately before the indicated unique line, followed by one blank line. Hashes cover complete UTF-8 source and proposed text files before any future provenance metadata maintenance. Retain existing element identities, native types, relationships, standing and source history. No additional component, service, public simulation contract or new model identity is proposed.

### [Calliope and Mechane-Foundation](../../../../../continuum/application/application-component/466ad8f75a954c0581b5bba090443849.md#mechane-foundation)

Insert before `#### Mechane engineering responsibilities`

Source SHA-256 `0b5d05d1be9ae3474de5575e0f79e0a66f23e1abc032fd9950e53c756a2d2f1f`  
Proposed SHA-256 `d1b7d369f38ef95834152d5d237db81f80f511699044b765d284ca234a08d114`

~~~~markdown
#### Emergency Security Containment

Calliope-Models defines the shared ContainmentStateEnum. MechaneSoftwareComponent
enforces containment locally and owns resource cessation. ContainmentState
is orthogonal to both LifecycleState and OperationalState. A STARTED component can be
HALTED. Only UNRESTRICTED permits consideration of functional work, subject to
all other controls. Mechane enforces the restrictions. UNKNOWN means trusted
standing has yet to be established. HALTED means a restriction remains in
force and resource cessation has been confirmed. Both inhibit functional
admission. Missing evidence alone cannot establish HALTED. Preserve every
known restriction while resolving uncertainty.

HALT may be directed by Themis or initiated autonomously by the component.
At a single local ordering point latch the restriction and inhibit functional
admission. Enter HALTING and initiate specialised resource cessation immediately.
Do not wait for the ordinary lifecycle or configuration lock, orderly completion,
functional worker availability, persistence, publication, audit delivery or
Central acknowledgement. HALT takes precedence over startup, reconciliation and
recovery. STOP and SHUTDOWN retain their ordinary cleanup duties and cannot
clear the latch. Account for work already admitted and preserve uncertain effects.

Each specialisation defines the affected resources, observable cessation criteria,
bounded confirmation policy and security escalation path. HALTED requires independent evidence
of cessation across that scope under an effective restriction. Explicit failure, loss of confirmed
cessation or expiry of the confirmation bound without proof requires HALT_FAILED,
continued inhibition and immediate security escalation. Expiry without
confirmation leaves actual resource effects uncertain.
Mechane enforces immediately regardless of infrastructure availability or
successful evidence capture. Preserve autonomous supervision, assessment,
reporting and authorised security management wherever safe. Do not restore
contained functional resources. If no safe authorised path survives, keep
functional admission closed, preserve uncertainty and escalate as soon as
possible. Use existing capabilities without additional coordination,
supervision or evidence-management frameworks.

Check standing at admission and when exposing newly acquired resources. Track
in-progress acquisitions, inhibit their use and retire any that lose a race
with HALT or termination. Check ownership and acquisition generation before
accepting completions or exposing acquisitions. Reject stale completions.
A later HALT or shutdown takes precedence over delayed startup or restoration.

Continue cessation after a valid early RELEASE. Keep admission closed and
retain HALTING while confirmation is pending or HALT_FAILED with escalation
while failure remains unresolved. Once cessation is confirmed and failures
resolved, check all applicable restrictions and trusted Themis standing.
A remaining restriction keeps confirmed resources HALTED. Use UNKNOWN when
standing cannot be established. Only trusted clearance of every applicable
restriction permits UNRESTRICTED. Ordinary lifecycle and operational
reconciliation govern subsequent activity under all other admission controls.
Preserve the prohibition on restarting a terminated object.

MeshRepeater retains private ownership of its production GossipRouter. Provide
only protected, encapsulated cessation and guarded restoration of that owned
resource to specialised inheritors. Retain ownership, configuration, credentials
and acquisition generation internally. Confirm listener and existing client
cessation independently of the running flag. Allow restoration only after
confirmed cessation, current ownership and all applicable gates. Fence concurrent
HALT and shutdown. Resource operations alone issue no security directive, change
no lifecycle or containment state and request no reassessment. Expose no raw
handle, public test control, independent binding framework or simulation path.
~~~~

### [Themis](../../../../../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md#mechane-enforcement)

Insert before `<a id="integrity-reporting-authority"></a>`

Source SHA-256 `f666384d872152516c9f921afbb5d551e193a67db80102fa2deb00ec58504868`  
Proposed SHA-256 `98629e6a7c40e97be7e7f224780b605bc9207c20a62be4d8d297f26c7cc8c21f`

~~~~markdown
**Emergency containment authority.** Themis owns security directives. Only Themis
may establish trusted containment standing and authorise RELEASE, including
after autonomous local HALT. Enforce authenticated,
authorised, current and replay-protected control at the target through the
existing plant agent and component enforcement points. A local trigger may
restrict its own component immediately. It confers no wider directive authority.

Essential-service designation confers no exemption from containment. Require
explicit Themis authority for each essential operation, its origin, scope and
path. Preserve the restricted purpose of bootstrap and recovery privileges.
No new grant or remote response is required for immediate local inhibition.

Match the complete Component Instance Topic or Component Role Topic in its
governed deployment scope. Any applicable restriction prohibits functional work.
Track each occurrence independently. Re-evaluate Role coverage on replacement.
Preserve a fresh lifetime identity. Establish explicit Themis continuity for any
applicable displaced Instance restriction before admission. Uncertain coverage
keeps admission closed. Hosting, parentage and shared agents imply neither
recursive targeting nor clearance. Include resources controlled by the target.

Central durably records authoritative directives and releases in PostgreSQL.
Preserve occurrence identity, ordered revision, target, issuer, authority,
reason, event and recording times, release reference and evidence correlation.
The host-local Satellite durably retains autonomous containment pending Central
reconciliation. Protect pending records against alteration, loss and rollback.
Keep custody separate from Central authority and Kleio audit. No Satellite
PostgreSQL dependency or extension of bootstrap journal privileges follows.

Persistence failure cannot prevent inhibition. Themis establishes standing from
trusted Central and applicable local evidence before functional startup or
replacement. Reconcile identical replays idempotently. Reject conflicting reuse.
Resolve uncertain commits by authoritative lookup. Retain pending custody until
confirmed durable correspondence. Communications loss, cache refresh, reconnect,
restart and absence of records cannot clear a restriction. If continuity cannot
be proved, preserve known restrictions, use UNKNOWN where standing is
unestablished and escalate. Require an
attributable Themis recovery determination covering the affected scope and lost
interval, reconciliation of surviving records and explicit release of known
applicable restrictions before establishing unrestricted standing.

Authenticate current Themis authority and immediately record and apply each
valid RELEASE to its exact HALT occurrence, including during HALTING or
HALT_FAILED. Apply identical retries once. Reject stale commands and conflicting
reuse. Preserve every other applicable Instance or Role restriction and later
HALT regardless of delivery order. RELEASE removes only the addressed security
restriction. It cannot cancel cessation, certify success, resolve failure,
clear operational holds or authorise functional resumption. Expiry alone
supplies no clearance.
~~~~

### [Kleio](../../../../../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#mechane-capture)

Insert before `<a id="kleio-point-in-time"></a>`

Source SHA-256 `1cc6a6d9e83d9af5fb3f11fadf7ef32c0649f4251b4c81a70ed8b61fa6cc81aa`  
Proposed SHA-256 `e48842aa5e0c429bfd3f0bfe345341656636f9292c46668020685989593fc660`

~~~~markdown
**Containment evidence.** Preserve the originating component and stable
occurrence correlation through issuance, autonomous initiation, inhibition,
cessation attempts and observations, failure, escalation, release and recovery.
Record applicable authority, target scope, safe reason, ordered action and
outcome, event and receipt times and unresolved effects. Audit is not Logging.
Distinguish Themis Satellite custody, Themis Central commitment and audit
submission from verified durable capture by Kleio Central. Initiate containment
even if capture fails. Secure pending evidence where possible, disclose loss
and reconcile by original occurrence without duplicate effects. Never manufacture a
receipt or waive mandatory capture for subsequent activity. Continue only
separately authorised essential operations under their existing controls.
~~~~

### [Kybernetes](../../../../../continuum/strategy/capability/ab05af1086b44ee3a866ff1beff76a5a.md#mechane-tracking)

Insert before `### Kybernetes state reconciliation`

Source SHA-256 `be54668a4055ecd5fdbc26aa26af9be1ea7ea0976a4aa64afcf707f52898ac2d`  
Proposed SHA-256 `1787acbf61bccdd6ef084e3a6e15cb19d0e64527c8d2d1b3447f0a85ac85ae35`

~~~~markdown
**Security containment and operational control.** Kybernetes independently
supervises and assesses operational conditions. Track security standing
and observed effectiveness separately from operational holds and
processing permission. Correlate the current instance and registration with
inhibition, affected resources, cessation evidence, failure and escalation.
Report discrepancies, observation time, freshness and uncertainty. Passive
reads cannot trigger reassessment or recovery. Preserve local watchdog ownership
and distinguish constituent health from controller assessment of collective
capability. Keep authorised supervision available where feasible.

Automatic clearance of SYSTEM_HALT removes only that operational hold. Neither
Kybernetes nor a healthy observation can release Themis containment. Themis
RELEASE supplies no processing permission. Apply both controls in either
clearing order, including during disconnection and replacement. Essential
recovery authority grants no general bypass of a security restriction.
~~~~

### [Echo](../../../../../continuum/strategy/capability/ef724d5bd6514f2694c8303370f108cb.md#mechane-logging)

Insert before `<a id="governed-logging-retrieval"></a>`

Source SHA-256 `88e338f118998fd921940320368da5295f599c69eb16b908a2cf019e1ab6b85a`  
Proposed SHA-256 `3279c26ccf4407ce1f834f350df33b202a9550f47e177073751210a7db758c8d`

~~~~markdown
**Containment diagnostics.** Use the existing per-origin logging path for
privacy-checked stage, scope class, safe reason, outcome, observation time and
approved correlation. Exclude credentials, directive bodies, PHI and unchecked
exception content. Preserve delivery uncertainty and backpressure controls.
Logging is not Audit. Echo supplies operational diagnostics only. Logging
failure cannot delay containment. Logs cannot substitute for audit evidence,
prove resource cessation or establish release authority.
~~~~

## Consequences and proof required before engineering acceptance

Use the [existing verification matrix](../../../paradeigma-0.1.0/001/after/mechane-security-containment-change-proposal.v000.001.md#verification-and-sequencing). Also demonstrate loss or corruption of local custody across host loss and Central failover, both release orders with SYSTEM_HALT, early release during a stalled bind and failed close, continued authorised supervision, evidence gaps and denial of stale callbacks. Establish enforceable per-resource confirmation bounds independently of ordinary shutdown timeouts. No implementation proof is claimed.

Within BL-0016 specify the protected local storage medium, integrity, capacity, loss detection and crash recovery, current signed control delivery, audit reconciliation, escalation bounds and CDI composition before relying on them. Preserve Calliope-only Foundation dependencies and one plant agent per existing service. Do not introduce a parallel resource manager. Themis Satellite custody does not confer release authority.

Only Paradeigma selects a specialised ParadeigmaMeshRepeater for each qualified domain. Demonstrate that the controller and authenticated management adapter reach the same scoped owner. Authorise the exact run, target, command and generation, reject replay and protect credentials. Induce and restore failure directly on one real router without public HALT, a directive, containment or lifecycle transitions, notification, reassessment or recovery assistance. Independently witness listener and client loss, unchanged JVM, five sibling routers and six gateways, resource cleanup across cycles and autonomous detection, reporting and recovery. Genuine containment prevails. Production resolves without Paradeigma.

Preserve the [accepted sequence](../../../../review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md#planning-baseline), BL-0018, DR-5 baseline controls, AC-7, Increment 004 and dependent execution, verification and acceptance gates. Escalate any inability to demonstrate faithful loss or safe restoration. No additional backlog or release target.
