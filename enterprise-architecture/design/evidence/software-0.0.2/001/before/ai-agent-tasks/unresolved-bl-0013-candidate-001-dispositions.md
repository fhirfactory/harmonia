Task-Issued-At: UNRESOLVED

# BL-0013 revision 000.004 · Candidate 001 disposition record

The Solution Architect issued the following instruction to Codex in this interaction. No attributable instruction-entry time was exposed. Its timestamp and filename prefix remain unresolved for Solution Architect treatment. HEAD was `a8a4436a83f05727d61859a57ed8a4223dc03f69`. The uncommitted input is preserved below.

## Operative instruction

~~~~markdown
# Codex Assignment — BL-0013 Candidate 001 HCRL Dispositions

## Authority

The Solution Architect has reviewed and accepted the six recommended dispositions from the independent Candidate 001 review.

Repository: `fhirfactory/harmonia`\
Branch: `feature/BL-0013-kybernetes-control-plane-initial-implementation`\
Review: `software-0.0.2/001`\
Candidate: `001`\
Architecture baseline: `1.1.42`

The independent review report is located at:

`enterprise-architecture/design/evidence/software-0.0.2/001/after/ai-agent-reports/20261213T052729Z-bl-0013-candidate-001-independent-review.md`

## Task

Update the pending HCRL for `software-0.0.2/001` to record the following **Solution Architect decisions**.

### DR-1 — Candidate disposition

**Accepted: Request Changes.**

Candidate 001 is retained as intermediate engineering evidence and the foundation for Candidate 002.

No software acceptance, release promotion or architecture change is authorised.

### DR-2 — Essential-service supervision

**Accepted: Complete AC-7.**

Implement and verify essential-service supervision for Echo and Kybernetes in accordance with the accepted architecture.

Preserve the distinction between individual member failure, degraded service and confirmed logical service loss.

Implementation mechanics remain Junie's responsibility.

### DR-3 — SYSTEM_HALT

**Accepted: Reject CentralEngine-loss quorum as the SYSTEM_HALT trigger.**

The accepted trigger is established loss of both members of the authoritative PostgreSQL HA pair.

Require independent qualification, database-independent propagation and host enforcement, together with automatic verified recovery.

No alternative halt trigger or architectural change is authorised.

### DR-4 — Implementation and verification

**Accepted: Complete outstanding obligations.**

Retain all implementation and verification gates.

Distinguish missing deliverables from unexecuted or insufficient tests.

Require evidence against the existing Test Plan and applicable predecessor System obligations.

The minor class-length convention issue is an engineering matter, not grounds for an architecture change.

### DR-5 — Engineering choices

**Conditionally accepted:**

- Host-owned operation contexts.
- Opaque SignedPassport HTTP header.

These remain subject to existing Themis contracts, privilege separation, identity binding, transport security and interoperability verification.

No additional privileges or authority changes are authorised.

The proposed alternative SYSTEM_HALT trigger is rejected under DR-3.

### DR-6 — Historical provenance

**Accepted: Preserve unresolved timestamps.**

Retain the original Task issuance timestamp and filename-prefix limitations explicitly as unresolved.

Do not infer or fabricate timestamps from report creation, filesystem metadata or subsequent interactions.

Preserve the recorded assignment-specific Test Plan selection without changing the standing of the accepted Test Plan.

Apply equivalent provenance treatment to the independent review Task.

## Governance instructions

1. Follow `AGENTS.md`, Architecture Review Praxis and applicable HCRL conventions.
2. Preserve the original Candidate 001 findings, decisions and review evidence.
3. Record these six dispositions as Solution Architect decisions, clearly distinguishing them from Codex recommendations.
4. Maintain `software-0.0.2/001` as **pending corrective implementation and verification**.
5. Do not mark the HCRL complete or declare Candidate 001 accepted.
6. Do not modify architecture, backlog, Test Plan or implementation code.
7. Do not stage, commit, tag, merge or push.

Create any Task/Report evidence required by the applicable governance Praxis, preserving original timestamps and source correspondence.

## Deliverable

Report:

- The exact files changed or created.
- Confirmation that all six dispositions were recorded.
- The resulting HCRL status.
- Any unresolved governance issues.
- Confirmation that implementation code and the Git index remain unchanged.

**Stop after recording the decisions. Do not begin Candidate 002 implementation or issue new instructions to Junie.**
~~~~

## Reviewed HCRL before disposition

`enterprise-architecture/design/review/software-0.0.2/hcrl-software-0.0.2-001.pending.md` at SHA-256 `73d61f13639da40947d6fd88e8a567d3b64d6b6eb7f98e076cdce2156b61fd90`. Relative references in this snapshot use the original HCRL directory.

~~~~markdown
<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision | Solution Architect disposition | Scope of confirmation |
| --- | --- | --- |
| [DR-1](#dr-1) | PENDING | Candidate 001 is a **partial** BL-0013 implementation candidate; disposition of its standing and next candidate scope. |
| [DR-2](#dr-2) | PENDING | Unimplemented AC-7 essential-service supervision (Echo and Kybernetes functional evidence). |
| [DR-3](#dr-3) | PENDING | Unimplemented database-independent SYSTEM_HALT on PostgreSQL pair loss (AC-8). |
| [DR-4](#dr-4) | PENDING | Unexecuted mandatory verification: PostgreSQL HA failover, multi-process two-Central/two-Agent, live Themis/Keycloak, Echo, representative non-Java HTTP participant, System cases. |
| [DR-5](#dr-5) | PENDING | Implementation choices requiring confirmation: Kybernetes-owned Themis operation contexts, SYSTEM_HALT corroboration rule, Passport header transport. |
| [DR-6](#dr-6) | PENDING | Provenance qualifications: unresolved Task-Issued-At and filename prefix; Test Plan 000.003 assignment-specific acceptance. |

# HCRL — BL-0013 Kybernetes Control Plane initial implementation

**Standing** · Pending. Implementation candidate submitted for independent Codex verification and Solution Architect
review. Nothing in this record constitutes software acceptance, release allocation or Git transition authority.

**Target** · `software-0.0.2/001`. Work specification: BL-0013 revision 000.004, Kybernetes Test Plan revision 000.003,
implementation assignment revision 000.003. Governing architecture: accepted Architecture 1.1.42
([completed HCRL 1.1.42/001](../../register/1.1.42/hcrl-1.1.42-001.complete.md)). Accepted software predecessor:
[software-0.0.1](../../register/software-0.0.1/hcrl-software-0.0.1-001.complete.md).

**Originating state** · Branch `feature/BL-0013-kybernetes-control-plane-initial-implementation`, HEAD
`a8a4436a83f05727d61859a57ed8a4223dc03f69`, clean tree before work.

**Resulting state (working tree, uncommitted)** · `pom.xml` module addition and new `kybernetes/` (api, agent, central).
Exact [Candidate 001 patch](../../evidence/software-0.0.2/001/after/20261213T041534Z-bl-0013-candidate-001.patch),
SHA-256 `2f90b07f65343e0abd92a6ae832fd14073a46f7ed2fbd134c7f808e48ea751b1`.

**Provenance** · [Task](../../evidence/software-0.0.2/001/before/ai-agent-tasks/unresolved-bl-0013-implementation-assignment.md) ·
[Implementation Report](../../evidence/software-0.0.2/001/after/ai-agent-reports/20261213T041543Z-bl-0013-kybernetes-implementation-report.md) ·
[Focused verify log](../../evidence/software-0.0.2/001/after/20261213T041534Z-bl-0013-kybernetes-focused-jdk21-verify.log) ·
[Solution-wide test log](../../evidence/software-0.0.2/001/after/20261213T041534Z-bl-0013-solution-wide-jdk21-test.log)

## Verification summary (JDK 21)

| Scope | Outcome |
| --- | --- |
| Kybernetes unit/component tests (API 8, Agent 13, Central 10) | PASS |
| Kybernetes live PostgreSQL 16.5 single-node ITs (4: target revisions and lost-commit recovery; registry and cache; control hold/halt/recovery; SYSTEM_HALT two-Agent quorum) | PASS |
| Live protected JGroups two-channel notice delivery | PASS |
| Solution-wide `mvn -B test` (804 tests) | PASS |
| PostgreSQL HA failover, multi-process, live Themis/Keycloak, Echo, Python participant, System | NOT EXECUTED |

Controlled fixtures (controlled clock, controlled authoriser, controlled mesh client, JDBC commit-fault proxy, supplied
Themis/recovery verdicts) are not claimed as integrated-contract proof.

<a id="dr-1"></a>
## DR-1 — Candidate standing

Candidate 001 implements CP-1 state representations and PostgreSQL authority, CP-2 Synkrisis XML validation,
activation, rollback and reconciliation, and CP-3 interfaces, host enforcement, global hold, SYSTEM_HALT quorum and
verified recovery boundaries, as detailed in the Implementation Report §2. Acceptance-criteria status (Report §4): AC-13
mostly verified; AC-7 unresolved; all other ACs partial.

**Proposed for disposition** · Treat Candidate 001 as a reviewable intermediate candidate; authorise a subsequent candidate
closing DR-2–DR-4, or record alternative scope.

**Disposition** · PENDING.

<a id="dr-2"></a>
## DR-2 — Essential-service supervision (AC-7)

Only injected `ControlRecoveryVerifier` and `ComponentEvidenceQualifier` boundaries exist. No Echo or Kybernetes
functional-evidence assessor, degraded/qualified/unavailable classification or live Echo test is present.

**Disposition** · PENDING.

<a id="dr-3"></a>
## DR-3 — Database-independent SYSTEM_HALT (AC-8)

Global SYSTEM_HALT is persisted in PostgreSQL after corroboration. When the PostgreSQL pair itself is lost, Agents fail
closed locally (heartbeat expiry; local halt latch on loss of both Centrals), but no protected database-independent halt
distribution is implemented.

**Disposition** · PENDING.

<a id="dr-4"></a>
## DR-4 — Unexecuted mandatory verification

Not executed: PostgreSQL primary/standby promotion and old-primary fencing; two-Central/two-Agent multi-process boot,
partition and rejoin; HTTPS route tests; live Themis with Keycloak; Echo essential-service; representative Python HTTP
polling participant (not delivered); Test Plan System cases. `KybernetesCentralEngine` has no `main` bootstrap or
deployment descriptors. `KybernetesHttpApiServer` is 505 lines (over the 500-line convention).

**Disposition** · PENDING (incomplete required verification needs explicit Solution Architect treatment).

<a id="dr-5"></a>
## DR-5 — Implementation choices for confirmation

1. Kybernetes registers 13 Kybernetes-owned operation contexts in the host `AuthorisationContextRegistry`, bound to
   existing Themis ACCESS/CHANGE functions; Themis vocabulary is unchanged and no policy grants are supplied.
2. SYSTEM_HALT requires both configured Central IDs missing, reported by at least two distinct Agent identities within a
   heartbeat-lease window measured in database time.
3. The HTTP CP-Mesh conveys the SignedPassport as an opaque Base64URL `X-Harmonia-Passport` header verified by Themis.

**Disposition** · PENDING.

<a id="dr-6"></a>
## DR-6 — Provenance qualifications

The Task-Issued-At timestamp and the Task filename prefix are UNRESOLVED and preserved without reconstruction. Test Plan
revision 000.003 governs this assignment by explicit Solution Architect selection recorded in the Task; the Test Plan
source bytes were not modified.

**Disposition** · PENDING.
~~~~
