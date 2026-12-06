Task-Issued-At: 2026-12-05T23:37:33.121Z

Event source: Junie session `session-261206-103646-o36v`, UserPromptEvent `prompt-261206-103733-1lwt`, `timestampMs` `1796513853121`. The UserPromptEvent contains the exact operative assignment.

Amendment (provenance maintenance, recorded 2026-12-06 in the same iteration): this record originally stated `Task-Issued-At: 2026-12-05T23:37:33.124Z`, taken from the session index `lastPromptAt` value `1796513853124`, and wrongly stated that the UserPromptEvent had no timestamp field. The UserPromptEvent itself carries `timestampMs` `1796513853121`, the governed Task-Issued-At event, so the value was corrected. The filename prefix `20261205T233733Z` is unaffected. [Pending HCRL DR-9][hcrl-dr9]

[hcrl-dr9]: ../../../../../review/software-0.0.0/hcrl-software-0.0.0-001.pending.md#dr-9

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Themis Policy Repository Framework implementation assignment

**HCRL target** · `software-0.0.0`, iteration `001`. [Pending HCRL][hcrl]
**Architecture baseline** · `1.1.29`. [Accepted Architecture HCRL][architecture-hcrl]
**Original backlog inputs** · [BL-0010 revision 000.002][bl0010] · [BL-0011 revision 000.002][bl0011]
**Originating state** · Branch `feature/BL-0010-Themis-Policy-Repository-Framework`, commit `93f62651c52751219c43b13a9684e6f01895c2fd`, tree `50f2c9c7b690b7421c237fe4f31418771b5f709b`.

[hcrl]: ../../../../../review/software-0.0.0/hcrl-software-0.0.0-001.pending.md
[architecture-hcrl]: ../../../../../register/1.1.29/hcrl-1.1.29-001.complete.md
[bl0010]: ../../../../../../../docs/backlog/BacklogItem-0010-Themis-Policy-Repository-Framework.v000.002.md
[bl0011]: ../../../../../../../docs/backlog/BacklogItem-0011-Themis-Policy-Vocabulary.v000.002.md

## Operative assignment (verbatim)

# Junie Assignment — Themis Policy Repository Framework

**Software increment:** `software-0.0.0 — Themis Foundation`  
**Primary backlog:** BL-0010 — Themis Policy Repository Framework  
**Related backlog:** BL-0011 — Themis Policy Vocabulary  
**Architecture baseline:** 1.1.29

## Objective

Deliver the generic Themis authorisation and Policy Repository foundation according to the accepted Harmonia architecture.

The outcome is a working, testable Java implementation supporting local authorisation decisions, authoritative policy management, distributed repository verification, Passport authority and restricted bootstrap/recovery.

## 1. Establish implementation authority

Read the repository's governing documents, particularly:

- `AGENTS.md`
- Architecture 1.1.29 and HCRL 1.1.29/001
- BL-0010 revision `000.002`
- BL-0011 revision `000.002`
- The accepted Themis Framework and Policy Encapsulation DRPs
- Software Development Praxis and Implementation Guide
- The software delivery roadmap

Verify that BL-0010 and BL-0011 have been accepted for implementation.

Their existing candidate text predates Architecture 1.1.29. Identify any required administrative corrections, obsolete references or substantive contract discrepancies.

**If backlog acceptance or an essential architectural contract is missing, complete the engineering assessment and report the issue before implementing affected production code.**

Do not independently grant backlog acceptance or change architectural authority.

## 2. Implementation responsibilities

Once implementation authority is established, deliver the BL-0010 framework against its nine acceptance criteria.

### Policy and adjudication

Implement the governed authorisation model:

- One selected Role per Passport.
- Role as the effective AuthorisationProfile composition root.
- Complete AuthorisationProfileItem adjudication.
- Accepted AND/OR matching semantics.
- Trusted InformationUnit revision and security-requirement facts.
- Explicit PERMIT, DENY and non-permit outcomes.
- Default-deny behaviour where required authority cannot be established.

### Themis Central

Provide the authoritative Policy Repository capability, including:

- Governed policy loading and revision establishment.
- Direct PostgreSQL persistence.
- Authorised management operations.
- Coherent revisions across active/active Central instances.
- Complete signed repository snapshots.
- Passport issuance, renewal, validity and revocation responsibilities.

### Themis Satellite

Provide JVM-local adjudication using verified repository authority:

- Authorised registration.
- Verified snapshot activation.
- Local decisions without a Central round trip for every request.
- Current Passport and Role verification.
- Revision and revocation handling.
- Configured disconnected-operation bounds.
- Fail-closed behaviour on known authority failure.

### Bootstrap and recovery

Implement the restricted Bootstrap Role and essential recovery contracts.

Bootstrap authority must remain independently verifiable and unavailable during normal OPERATIONAL operation.

Provide the protected occurrence journal required by the accepted architecture.

Journal custody must not be represented as authoritative Kleio AuditEvent capture.

## 3. Implementation boundaries

BL-0010 owns the **generic framework**.

BL-0011 owns release-specific vocabulary, named policies, Role compositions and generated dictionary content.

Coordinate the interfaces, but do not embed release-specific policy semantics inside the generic framework.

Do not implement the internal responsibilities of Kybernetes, Kleio, Logging, Petasos or Mnemosyne under this assignment.

Use representative hosts, controlled dependencies and synthetic fixtures where permitted by the backlog.

Do not claim that fixture-based verification establishes completed downstream integration.

## 4. Engineering discretion

You own the internal engineering design.

Select appropriate Java structures, concurrency approaches, persistence schemas, algorithms, testing techniques and component organisation consistent with the governing contracts.

Use the established Harmonia Maven build and implementation conventions.

Prefer straightforward, maintainable engineering over unnecessary abstraction.

Do not introduce alternative authorisation frameworks or redesign accepted architecture.

Raise genuine architectural conflicts rather than silently choosing new semantics.

## 5. Verification

Provide automated evidence corresponding to BL-0010 AC-1 through AC-9.

Include positive and negative adjudication, policy revision changes, Passport validity and revocation, signature and trust failures, repository availability, restricted bootstrap and recovery.

Distinguish:

- Verified implementation behaviour.
- Infrastructure integration actually exercised.
- Behaviour demonstrated only through fixtures.
- Capabilities deferred to subsequent increments.

Record the actual test and build results.

## 6. Deliverables

Produce:

1. The implementation within the established Harmonia Maven structure.
2. Automated tests and supporting test infrastructure.
3. Documentation of exposed contracts and operational prerequisites.
4. Acceptance-criteria-to-verification correspondence.
5. An implementation report identifying completed work, outstanding issues and deferred integration.
6. Any architecture or backlog discrepancies requiring Solution Architect disposition.

Do not alter the accepted architecture, roadmap or backlog scope without authorisation.

**Do not commit, push or merge.**

Stop at implementation review and report the exact changed-file inventory.