<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Mechane Foundation · preflight and reconciliation

Candidate only · [review](../../../../review/1.1.50/hcrl-1.1.50-001.pending.md) ·
[issued scope](../before/assignment.md) · [replacement text](proposal.md)

## Origin

On feature/BL-0016-Mechane-Foundation, HEAD 9e7d597e0b4b7cba14e960dc5c1d80c9f7d198d4
(Increment 1) directly follows [1.1.48](../../../../register/1.1.48/hcrl-1.1.48-001.complete.md)
23065613a01afa858908926723505eb9e1c043af. The index has no staged delta.
The two 1.1.45 Stage B Task/Report paths occur in that commit delta, with no current changes.
[Entry inventory](../before/entry.txt) records the five tracked edits and 38 untracked files,
including the 1.1.49 publications, register, evidence and backlog. No authorship inferred.
The root version is 1.1.49, previous 1.1.48. All eight
[incorporated hashes](../../../1.1.49/001/after/verification/incorporated.sha256)
match. The [complete 1.1.49 record](../../../../register/1.1.49/hcrl-1.1.49-001.complete.md)
governs despite the retained pending copy. No 1.1.50 review, register or evidence at entry.
These uncommitted inputs need preservation with any future authorised transition.

The two historical Task timing exceptions cover 1.1.49 design and application alone.
Serial runs at 420 and 600 seconds remain TIMEOUT. Qualified grouped verification
(105 tests and 20 byte-identical outputs) applies only there. Preserve 19 classification
uncertainties, PDF warnings (32 overfull and 4,459 underfull boxes), limited sampling
and absence of actual Archi import.

[Software review](../../../../review/software-0.0.4/hcrl-software-0.0.4-001.pending.md)
DR-1–4 remains pending. Its uncommitted-source description records submission time.
HEAD now includes 161 Calliope paths in the parent delta. Preserve the
[import register](../../../software-0.0.4/001/after/import-reconciliation-register.md)
and source/test/correction evidence there against BL-0016 000.002.
Reported at pin 3c03750a6863b2c48343c4fbe8c4e19fd846b6cf on
fhirfactory/harmonia-canonical-model feature/hcim-candidate-model were 79 ArchiMate,
37 datatype, 11 support, 30 test sources and three unchanged fixtures, retaining three
core implementations. Reported comment-only correction covers 157 headers and 127
production JavaDocs with zero executable differences. Historical HCIM 537, Calliope
539 and earlier reactor 2,184 successes retain the Kleio native stream warning.
Mark reports inspection and subsequent successful `mvn -B -ntp clean verify`.
No independent rerun or disposition here. Four existing I1 Task/Report format FAILs
and missing event times remain open. Preserve software DR-5–7 as original proposals.
Restricted [0.0.2](../../../../register/software-0.0.2/hcrl-software-0.0.2-001.complete.md)
is last completed in this sequence. [Kleio](../../../../review/software-0.0.3/hcrl-software-0.0.3-001.pending.md),
direct predecessor, allocation and [Paradeigma obligations](../../../../../testing/plans/system-test-plan.md#integrated-paradeigma-gate)
remain unresolved.

## Decision correspondence

Numbers 48 and 49 denote the linked registered HCRLs above. Compare
[000.003](../../../../../backlog/BacklogItem-0016-Mechane-Foundation.v000.003.md),
[Note 000.001](../../../../../implementation/bl-0016-increment-2-design-note.v000.001.md),
[49 reconciliation](../../../1.1.49/001/after/increment-2-reconciliation.md) and
[Junie draft](../../../software-0.0.4/001/after/proposed-junie-increment-2.md).
The DR column keys both the new proposal and engineering options.

| Assignment / DR | Accepted before and planning difference | Proposed after / affected evidence |
| --- | --- | --- |
| §§2–3,10 / 1 | 48 DR-1–7,14 and 49 DR-4 put SoftwareComponent in Calliope with a narrow exception. Activity 2, Note 2C and Junie step 3 follow it. | Preserve I1 AC-1–3. Move both extensions and lifecycle to Foundation, drop unused permission prospectively. AC-4–7,10–11. |
| §§4,10 / 2 | 48 DR-8–13,22 and 49 DR-1–3 already end identity at termination. Note leaves namespace open and proposes getChildren. | Plant solution name, one runtime accessor, atomic inverse removal, distinguish registration epochs. Retain record and protected resources. AC-4–6,15. |
| §§4.2–5.1 / 3 | 48 DR-19/21 already nest file segments. 49 DR-3 controls snapshot replacement. Note admission lock and assignable reads are suggestions. | Bootstrap and ordered authorised reconciliation, effective evidence and blocked discrepancies. AC-6,11–12,14. |
| §§4.2,5.2 / 4 | 49 DR-4 and Note lifecycle defer CDI parenting. Junie proposes root tests only. | Preserve actual root tests in 2B. Add explicit context and configured children in 3A, supervised readiness in 3B. AC-5–7,10–12,16. |
| §6 / 5 | 48 DR-20–22 already supersede private agents. 49 DR-5 requires shared views. Note map is illustrative. | One three-contract KybernetesAgent, individual enforcement and forwarding, shared state/config handles. AC-7,10,13–16. |
| §§7–8 / 6 | 48 DR-13/22 distinguish assessment and permission. Note defers watchdog, no common challenge protocol. | Plant provides execution, actor owns activities and assessment. AC-6,15,17. |
| §§9.1–3 / 7 | 48 DR-18 and AC-9 explicitly give each actor ownership. Note leaves metrics sharing open. | Transfer ownership to plant KybernetesAgent, preserve local capture and attribution. AC-9,15,18. |
| §9.4 / 8 | 48 DR-18 defers calculation and publication, Activity 3 excludes aggregation. | Introduce calculated UTC windows and lifetime reports. Durable history stays deferred. AC-9,18. |
| §§6.2,10–13 / 9 | 48 DR-15–17,23–24 defer concrete types and delivery. 49 DR-5 already rejects host substitution. | Advance four types and bindings conditionally. Keep typed associations, Mesh and delivery evidence separate. AC-7–8,11,13–18, MC-01–06. |

## Source correspondence

Read paths relative to the repository at HEAD. These reuse candidates establish no provider readiness.

| Source | Reuse and gap |
| --- | --- |
| calliope model.cim.Element and cim.archimate.application.ApplicationComponent | Public no-arg and digest construction, final children(), digest() and traversal constrain proxies. No runtime graph here. |
| model.core.naming.Topic, TopicMask and core.operations.entity.datatypes.SoftwareComponentInstanceReference | Use matches and canonical codecs. Topic.equals uses qualifier/value pairs. Reference equality compares ordered entries with versions, exact solutionName and id. |
| pom.xml, calliope/pom.xml and mechane/ | No Mechane reactor entry or tracked Foundation source, no direct Calliope Jakarta lifecycle/CDI declaration to remove. New utility, context, runtime base and provider contracts need allocation. |
| kybernetes-agent KybernetesAgent and kybernetes-api ComponentIdentity | Final AutoCloseable agent exposes start/admit/identity, registration and control observations. Positive incarnation supplements reference. Reconcile class shape, lifecycle and three new responsibilities before extension. |
| themis-satellite SatelliteAgent | authorise with signed passport and request, signed heartbeat and snapshot handling. Bind decisions and expiry through an adapter with originating PEP context. No assumed per-plant CDI binding. |
| kleio-core AuditAgent | Constructor binds one component and Host. auditContent takes origin. Sharing needs verified origin-specific configuration and obligation checks, beyond changing scope. |
| echo-satellite LogEventForwarder | forward(LogEvent) returns DeliveryOutcome. Adapt existing delivery semantics behind proposed LogForwarder. No Foundation import of Echo types. |

[Principle navigation](../../../../../governance/architectural-axioms.md) grounds the assessment.
AX-03/04 preserve native contracts and delegate mechanics to CDI/Camel. AX-06/07/18 keep
control, authorisation and evidence with their owners across shared infrastructure.
AX-08/09 bound telemetry and separate it from audit. AX-10/14/15 require distinct
host, recipient, grant, freshness and uncertain completion under failure. AX-17 keeps
unproven mappings and changes pending. This is a scoped middleware proposal, with
no new clinical information authority, persistence owner or completion claim.
