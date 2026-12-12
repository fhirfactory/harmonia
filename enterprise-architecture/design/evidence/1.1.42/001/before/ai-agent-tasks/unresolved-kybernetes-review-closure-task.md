Task-Issued-At: UNRESOLVED

Event source: Original instruction-entry timestamp unavailable in attributable interaction context; Solution Architect treatment required before closure.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Architecture 1.1.42 review closure Task

The current user instruction supplies the Solution Architect dispositions below and authorises revision of the pending package. The [prior pending HCRL][prior] preserves the exact reviewed content and existing DR identities.

```
# Codex Task — Architecture 1.1.42 Review Closure

**Repository:** `fhirfactory/harmonia`\
**Branch:** `feature/BL-0013-kybernetes-control-plane-initial-implementation`\
**Architecture predecessor:** 1.1.41\
**Proposed successor:** 1.1.42\
**Review:** `1.1.42/001`\
**Software increment:** `software-0.0.2`

## Objective

Incorporate the Solution Architect's three accepted decisions into the pending Architecture 1.1.42 review.

Reconcile the architecture candidate, BL-0013 and Kybernetes Test Plan.

Prepare the complete candidate for final Solution Architect acceptance.

**Do not commence implementation or publish Architecture 1.1.42.**

## DR-1 — Target completeness and ingress

**ACCEPTED**

For `software-0.0.2`:

- The Administrator is accountable for the completeness of the XML Operational-Target-State declaration.
- Kybernetes.Synkrisis validates the declaration and reconciles it against Current-State.
- Themis authorises submission and activation.
- Ingress may operate during `STARTING`, provided its admission and durability obligations are satisfied.
- Ingress availability does not establish system-wide processing permission.
- Automatic derivation from Pub/Sub, Praxis and Digital Twin definitions remains deferred.

## DR-2 — Target revisions and permission validity

**ACCEPTED**

- Target activation immediately supersedes earlier permissions at the authoritative control plane.
- Connected Agents enforce updated decisions.
- Isolated Agents may continue under their last valid permission until the established heartbeat timeout expires, unless locally known restrictions invalidate it sooner.
- Isolated Agents cannot renew permission.
- Reconnection requires current target revision, authority and readiness verification.
- Known `SYSTEM_HALT`, Themis revocation and integrity failures take precedence.
- Preserve qualified HA evidence, essential-service supervision and verified automatic recovery requirements.

## DR-3 — CP-Mesh interfaces

**ACCEPTED**

Establish five named interfaces:

1. `Kybernetes-JGroups-CP-Mesh`
2. `Kybernetes-HTTP-CP-Mesh`
3. `Kybernetes-HTTP-OAM-API`
4. `Kybernetes-RESTful-Metrics-API`
5. `Kybernetes-RESTful-Logging-API`

The fifth identifies the existing Echo-owned `Echo-Log-Access-API`. Do not introduce a duplicate implementation.

The two CP-Mesh interfaces expose equivalent logical capabilities:

- Registration and re-registration.
- Heartbeats and operational observations.
- Operational-state reporting.
- Effective processing permission.
- Enforcement-outcome reporting.
- State-change reception.
- Deregistration and orderly shutdown.

Java components use JGroups notifications.

Python and other non-Java components use HTTP polling.

The OAM API owns administrative operations, target-state revision management, activation, rollback and governed operational queries.

The Metrics API remains observational.

Historical JGroups-RMI operations carry forward only where consistent with these contracts.

## Architectural reconciliation

Verify that the candidate explicitly recognises **Kybernetes.Synkrisis** as the foundational reconciliation capability of the operational control plane.

Confirm that:

- Current-State represents qualified runtime observations.
- Operational-Target-State represents declared operational obligations.
- Synkrisis determines whether Current-State satisfies the complete effective Operational-Target-State.
- Harmonia cannot be declared `OPERATIONAL` without current, authoritative evidence of satisfaction.
- The distributed State-Cache supports reconciliation without becoming an independent durable authority.
- PostgreSQL retains authoritative target revisions and durable operational decisions.
- Dynamic XML activation and rollback are governed, atomic and versioned.
- Rollback creates a new revision and triggers fresh reconciliation.

Preserve existing component responsibilities and release boundaries.

## Backlog and verification

Reconcile:

- BL-0013 revision 000.003.
- Kybernetes Test Plan revision 000.002.
- Proposed Junie assignment revision 000.002.

Prepare successors only where corrections are necessary.

Ensure the Test Plan covers the three engineering checkpoints:

1. **CP-1:** State representations and distributed consistency.
2. **CP-2:** Synkrisis reconciliation and operational-readiness determination.
3. **CP-3:** Enforcement, failure handling and recovery.

These are checkpoints within `software-0.0.2`, not separate releases.

Preserve Junie's implementation autonomy.

## Governance and deliverables

Follow `AGENTS.md`, Architecture Review Praxis, Software Development Praxis and Architecture Change Provenance.

Prepare:

1. Updated pending HCRL `1.1.42/001` with the three accepted dispositions.
2. Reconciled architecture candidate.
3. Corrected BL-0013 successor, if required.
4. Corrected Test Plan successor, if required.
5. Updated proposed Junie assignment.
6. Final review and verification report.

Preserve original evidence and unresolved provenance qualifications.

Do not modify production implementation.

Do not stage, commit, push, merge, tag or publish an architecture release.

**Stop for final Solution Architect acceptance.**

### Governing principle

Kybernetes is Harmonia's operational management system.

**Synkrisis is its foundational reconciliation capability, not an additional analytical subsystem.**
```

[prior]: ../hcrl-1.1.42-001-before-review-closure.md
