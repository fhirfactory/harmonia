Task-Issued-At: 2026-12-06T11:04:28.579Z

Event source: Junie session `session-261206-103646-o36v`, UserPromptEvent `prompt-261206-220428-u11g`, `timestampMs` `1796555068579`.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Themis Foundation package encapsulation correction

**HCRL target** · Software `software-0.0.0`, iteration `001`. [Pending HCRL DR-10][hcrl]
**Accepted work specifications** · [BL-0010 revision 000.003][bl0010] · [BL-0011 revision 000.003][bl0011]
**Architecture baseline** · 1.1.29. The implementation is a candidate under review, not an accepted software release. This task directs correction to existing Harmonia object-oriented engineering standards; it does not authorise an architecture, scope, Maven-release or software-release change.

[hcrl]: ../../../../../review/software-0.0.0/hcrl-software-0.0.0-001.pending.md
[bl0010]: ../../../../../../../docs/backlog/BacklogItem-0010-Themis-Policy-Repository-Framework.v000.003.md
[bl0011]: ../../../../../../../docs/backlog/BacklogItem-0011-Themis-Policy-Vocabulary.v000.003.md

## Operative instruction (verbatim)

The instruction was issued as plain text; its content is reproduced below.

````text
# Junie — Themis Foundation Implementation Review

First, thank you for the substantial engineering effort involved in implementing BL-0010 and BL-0011.

However, **the implementation is not accepted in its present form**.

The problem is not primarily whether the code compiles, whether the tests pass, or whether the functional acceptance criteria have been satisfied.

The problem is that **the implementation does not demonstrate compliance with Harmonia's established object-oriented engineering standards**.

These standards were established before this assignment and are documented in the Harmonia Implementation Guide.

## 1. Package organisation

The implementation has introduced large, flat packages containing unrelated domain objects, value sets, interfaces, operational contracts and implementation responsibilities.

For example:

- `net.fhirfactory.harmonia.model.core.security`
- `net.fhirfactory.harmonia.themis.api`
- Technical groupings within Themis Central that distribute cohesive responsibilities across generic `service` and `persistence` packages.

This is contrary to the intended concept-oriented, object-encapsulated package organisation established in the Implementation Guide.

The guide already describes the use of cohesive conceptual packages, supported where appropriate by `datatypes`, `valuesets`, `factory`, `base` and other justified subordinate packages.

These are not new requirements.

## 2. Separation of concerns

The implementation also appears to expose internal middleware and infrastructure responsibilities through packages intended to provide shared conceptual or application-facing contracts.

For example, repository snapshot verification, distributed control communication, occurrence journalling and application authorisation are not interchangeable conceptual responsibilities.

Their presence in the same API package requires reconsideration.

Harmonia's architectural intent is that business application developers operate primarily against conceptual contracts.

They must not be required to understand the middleware and technology mechanisms that implement those contracts.

## 3. Engineering autonomy

You were deliberately given substantial implementation autonomy.

That autonomy includes selecting classes, algorithms, persistence strategies, concurrency mechanisms and other engineering details.

**It does not include disregarding the established Implementation Guide.**

The Solution Architect should not need to prescribe individual package locations, class decompositions or encapsulation decisions.

Those are engineering responsibilities that you are expected to discharge competently within the governing standards.

## 4. Required action

Rework the implementation to conform to the existing Harmonia Implementation Guide.

In particular:

1. Establish cohesive, concept-oriented package boundaries throughout Calliope and Themis.
2. Apply appropriate object-oriented encapsulation and separation of concerns.
3. Distinguish conceptual/application-facing contracts from internal middleware and technology contracts.
4. Preserve the agreed Maven module ownership and acyclic dependency structure.
5. Preserve accepted architecture, domain semantics, functional behaviour and persistence contracts.
6. Update affected imports, dependencies, tests and documentation.
7. Verify the refactored implementation through the applicable unit, integration and infrastructure tests.

**You own the engineering solution.**

Do not ask the Solution Architect to design the package structure for you.

Do not introduce new architectural concepts, capabilities or abstractions merely to rationalise the existing implementation.

## 5. Review expectations

This is not a request for another conformance report explaining why the existing structure might be acceptable.

It is an instruction to **correct the implementation**.

The existing Implementation Guide is the governing engineering standard.

If you discover a genuine contradiction between that guide and the accepted architecture, identify the specific conflict for adjudication. Otherwise, resolve ordinary implementation and organisation decisions yourself.

The implementation remains a candidate until the corrected code and its functional verification are available.

No Git commit, push, merge, software release allocation or HCRL closure is authorised.

**Please complete the engineering work to the standard already established for Harmonia.**
````