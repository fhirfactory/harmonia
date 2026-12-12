Report-Produced-At: 2026-12-03T22:54:29.054794Z

Event source: architecture_review_evidence.emit_record system UTC clock immediately after completed initial Report emission; field/filename synchronization is provenance maintenance.

# Themis Bootstrap Role amendment

Incorporated the Solution Architect's accepted Bootstrap Role decision in the
two Themis DRPs and the pending HCRL 1.1.29/001 Continuum candidate. The DRPs
retain their filenames and revision identifiers. The preceding Role
specialisation versions and candidate remain in their original evidence
locations. [Operative Task](../../before/ai-agent-tasks/unresolved-themis-bootstrap-role.md)
· [Pending HCRL](../../../../../review/1.1.29/hcrl-1.1.29-001.pending.md)

## Result

The immutable Themis bootstrap policy defines the restricted Bootstrap Role
as an AuthorisationProfile specialisation, eligible deployment identities,
and only the privileges required for essential bootstrap and recovery.
Themis verifies the identity and its authority to assume the Role independently
of PostgreSQL, Kleio and other Harmonia services. Established Role composition
and complete-item adjudication apply. Bootstrap Role authority is unavailable
during normal OPERATIONAL operation even while valid bootstrap credentials
remain present. Normal operation continues to require the authoritative
PostgreSQL repository. The protected recovery journal, later Kleio import and
normal mandatory audit remain in force.
[Framework §9.1](../bootstrap-role/amended-drps/DRP-Authentication-Authorisation-Framework.Draft.000.010.md)
· [Policy §3.6](../bootstrap-role/amended-drps/DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.009.md)

DR-6 records pre-repository Role authority as resolved by Solution Architect
decision. No new architectural conflict was identified in this amendment.
The open Passport establishment and lifecycle evidence, IU compatibility and
trusted facts, and Kybernetes control recovery qualifications keep their
prior dispositions. [DR-6](../../../../../review/1.1.29/hcrl-1.1.29-001.pending.md#dr-6)

Only the existing Themis element changes relative to the Role specialisation
candidate. The cumulative patch is based on accepted Architecture 1.1.26,
Git `dc30cfbc`. Canonical and Exchange identities and relationships are
preserved. The release authority, live Continuum, delivery roadmap and HEAD
retain their existing state. The revised candidate awaits Solution Architect
review in the same iteration.
[Amended patch](../bootstrap-role/infrastructure-continuum.proposed.patch)
· [Element correspondence](../bootstrap-role/element-reconciliation.json)
· [Prior candidate](../role-specialisation/infrastructure-continuum.proposed.patch)

## Validation

- **PASS** — The cumulative patch reconstructed the verified Markdown tree
  byte for byte. Comparison with the prior candidate found one amended
  element in both Markdown and Exchange. The other Exchange sections,
  including relationships, Views and organisations, are byte-identical.
- **PASS** — Canonical validation, manifest, current local links, and
  Exchange XSD and references. Reader and narrative RAD reproduction passed.
  The DRP checks verified the Bootstrap Role contract, amendment scope and
  preservation of the journal and operational persistence responsibilities.
- **PASS** — 27 focused evidence and release tooling tests.
- **UNRESOLVED** — Maven found no ArchUnit test sources and executed zero
  tests. Original Task issuance events remain unavailable. Actual Archi
  transport was outside these checks.

[Exchange candidate](../bootstrap-role/Harmonia-Architecture.candidate.xml.gz)
· [Validation results](../bootstrap-role/validation-results.json)
