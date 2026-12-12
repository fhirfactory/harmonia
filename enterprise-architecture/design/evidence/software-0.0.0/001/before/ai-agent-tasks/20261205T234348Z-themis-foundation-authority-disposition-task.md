Task-Issued-At: 2026-12-05T23:43:48.952Z

Event source: Junie session `session-261206-103646-o36v`, UserAsyncResponseEvent timestamp milliseconds `1796514228952`.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Themis Foundation authority disposition and clarifications

**HCRL target** · `software-0.0.0`, iteration `001`. [Pending HCRL][hcrl]
**Assignment clarified** · [Themis Foundation implementation assignment][assignment]

[hcrl]: ../../../../../review/software-0.0.0/hcrl-software-0.0.0-001.pending.md
[assignment]: 20261205T233733Z-themis-foundation-implementation-assignment-task.md

## Solution Architect responses (verbatim)

### BL-0010 revision 000.002 disposition

**Question** · What is your disposition for BL-0010 revision 000.002 (Themis Policy Repository Framework)?

**Answer** · Accept, revise first

### BL-0011 revision 000.002 disposition

**Question** · What is your disposition for BL-0011 revision 000.002 (Themis Policy Vocabulary)? BL-0010 needs representative policy content to be verified against.

**Answer** · Accept in principle, but prepare BL-0011 revision 000.003 with administrative corrections against Architecture 1.1.29, consistent with BL-0010. Submit for Solution Architect acceptance before implementation. BL-0011 remains responsible for the governed vocabulary and generated dictionary; BL-0010 may use synthetic fixtures during framework development.

### Software increment identity and predecessor

**Question** · How should the software-0.0.0 increment identity and its predecessor be established?

**Answer** · Accept roadmap amendment; Accept software-0.0.0 as the first foundational delivery increment, with no asserted software-release predecessor. Use the current source baseline, retain Maven version 0.1.0-SNAPSHOT, and preserve all previously accepted software HCRLs and implementation evidence. This authorises the roadmap amendment, not production implementation.

### Live infrastructure verification

**Question** · How should the live infrastructure that AC-1 and AC-5 ask for (Keycloak OIDC, a shared PostgreSQL HA pair, active/active Central) be verified in this assignment?

**Answer** · Use Testcontainers with real Keycloak and a genuine two-instance PostgreSQL HA configuration. Verify actual active/active Themis Central operation, coherent repository revisions, failover and recovery. Simulated HA behaviour is insufficient for final acceptance of AC-5. Junie may use fixtures for incremental development, but must distinguish fixture-based verification from live infrastructure evidence. Report any infrastructure acceptance criteria that cannot be demonstrated as incomplete.

### Formal provenance and pending HCRL

**Question** · May I create the formal Task/Report provenance records and a pending software HCRL under enterprise-architecture/design/{evidence,review}/software-0.0.0/001/?

**Answer** · Yes, create them; Authorise creation of the formal Task Details, Implementation Report and pending HCRL under software-0.0.0/001. Preserve complete provenance and acceptance-criteria evidence. The HCRL must remain pending until Solution Architect review and acceptance. No independent acceptance, Git commit, push or merge is authorised.