Task-Issued-At: 2026-12-06T02:08:23.735Z

Event source: Junie session `session-261206-103646-o36v`, UserPromptEvent `prompt-261206-130823-egu1`, `timestampMs` `1796522903735`.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Themis Foundation implementation commencement

**HCRL target** · Software `software-0.0.0`, iteration `001`. [Pending HCRL DR-2, DR-3 and DR-10][hcrl]
**Accepted work specifications** · [BL-0010 revision 000.003][bl0010] · [BL-0011 revision 000.003][bl0011]
**Architecture baseline** · 1.1.29. The Solution Architect accepted BL-0010 and BL-0011 revision 000.003 for implementation and authorised implementation under this increment. The implementation candidate remains subject to Solution Architect review and acceptance.

[hcrl]: ../../../../../review/software-0.0.0/hcrl-software-0.0.0-001.pending.md
[bl0010]: ../../../../../../../docs/backlog/BacklogItem-0010-Themis-Policy-Repository-Framework.v000.003.md
[bl0011]: ../../../../../../../docs/backlog/BacklogItem-0011-Themis-Policy-Vocabulary.v000.003.md

## Operative instruction (verbatim)

The instruction was issued as plain text; its content is reproduced below.

````text
# Junie Task — Commence Themis Foundation Implementation

**Increment:** `software-0.0.0`  
**HCRL:** `software-0.0.0/001`  
**Architecture baseline:** `1.1.29`

## 1. Solution Architect authorisation

The Solution Architect explicitly accepts:

- **BL-0010 revision 000.003** — Themis Policy Repository Framework.
- **BL-0011 revision 000.003** — Themis Policy Vocabulary.

Implementation under `software-0.0.0/001` is authorised.

Record these dispositions in the pending HCRL and update the backlog standing accordingly, preserving revision history and provenance.

## 2. Implementation scope

Implement the accepted BL-0010 and BL-0011 contracts, including their respective acceptance criteria.

Use the agreed Maven module ownership:

| Module | Responsibility |
|---|---|
| `calliope` | Shared information and domain models |
| `themis-api` | Infrastructure-independent integration contracts |
| `themis-core` | Shared policy validation, composition, adjudication and verification |
| `themis-central` | Authoritative repository, PostgreSQL persistence, Passport lifecycle, snapshot signing and bootstrap/recovery |
| `themis-satellite` | JVM-local adjudication, registration, snapshot activation, Passport currency and disconnected-operation handling |

Preserve acyclic dependencies.

Both Central and Satellite may use JGroups. PostgreSQL persistence remains Central's responsibility.

Keycloak remains an external identity provider accessed through provider-independent integration.

## 3. Engineering authority

Junie owns implementation decisions within the accepted architectural contracts.

Select appropriate internal structures, algorithms, concurrency mechanisms, persistence schemas and test arrangements.

Do not seek approval for ordinary engineering choices.

Escalate substantive architectural contradictions or genuinely unresolved authority decisions.

## 4. Verification

Demonstrate BL-0010 AC-1–AC-9 and BL-0011 AC-1–AC-5.

Use automated tests and actual infrastructure where required.

The final acceptance evidence must include:

- Real Keycloak authentication.
- A genuine two-instance PostgreSQL HA configuration.
- Active/active Themis Central operation.
- Repository revision coherence and recovery.
- Local Satellite authorisation and Passport validity/revocation.
- Restricted bootstrap and protected occurrence-journal behaviour.

Fixtures may support development but must not be presented as completed live integration.

Retain the accepted Architecture 1.1.29 DR-6 obligations and their assigned ownership.

## 5. Delivery and governance

Maintain the pending HCRL and the implementation evidence.

Document implementation outcomes, verification results, remaining qualifications and deferred integrations.

Do not change the accepted architecture, backlog scope, software roadmap or Maven release version without separate authority.

**No Git commit, push or merge is authorised.**

Submit the implementation candidate and evidence for Solution Architect review.

## 6. Proceed

The backlog acceptance gate is now satisfied.

**Begin implementation.**
````