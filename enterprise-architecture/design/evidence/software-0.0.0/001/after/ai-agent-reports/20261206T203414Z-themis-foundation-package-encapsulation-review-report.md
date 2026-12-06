Report-Produced-At: 2026-12-06T20:34:14.734Z

Event source: Junie session `session-261206-103646-o36v`, `FileChangesBlockUpdatedEvent` step `da9083a0-a33f-4e4d-9c79-9e7a15a6ef82`, `timestampMs` `1796589254734`.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Themis Foundation package encapsulation correction report

**HCRL target** · Software `software-0.0.0`, iteration `001`. [Pending HCRL DR-10][hcrl]
**Task** · [Themis Foundation package encapsulation correction][task]
**Accepted work specifications** · [BL-0010 revision 000.003][bl0010] · [BL-0011 revision 000.003][bl0011]
**Architecture baseline** · 1.1.29. This report records a corrective implementation review. The integrated candidate and software release remain pending Solution Architect review and acceptance.

[hcrl]: ../../../../../review/software-0.0.0/hcrl-software-0.0.0-001.pending.md
[task]: ../../before/ai-agent-tasks/20261206T110428Z-themis-foundation-package-encapsulation-review-task.md
[bl0010]: ../../../../../../../docs/backlog/BacklogItem-0010-Themis-Policy-Repository-Framework.v000.003.md
[bl0011]: ../../../../../../../docs/backlog/BacklogItem-0011-Themis-Policy-Vocabulary.v000.003.md
[implementation-report]: 20261206T063153Z-themis-foundation-implementation-report.md

## Outcome

The implementation was reorganized to follow the concept-oriented package guidance in the Harmonia Implementation Guide while preserving the accepted architecture, Themis semantics, persistence contracts, Maven module ownership and dependency direction. Application developers now consume the conceptual `themis-api` contracts; snapshot verification, distributed control, journalling, audit and operational control mechanisms are separated into their owning implementation modules.

No new architectural capability or domain concept was introduced. No Maven POM, root Maven version, Architecture release identity, backlog scope, persistence schema, or accepted software-release standing was changed. No commit, push or merge was performed.

## Package and file inventory

The original implementation report [retains the Foundation candidate inventory][implementation-report]. This review's source relocation and package-documentation inventory is:

- **Calliope models:** `model.core.security.policy` now contains `SecurityContext`, `AuthorisationConcern`, `AuthorisationPrivilege`, `AuthorisationProfileItem`, `AuthorisationProfile` and `Role`; `policy.datatypes` contains the explicit temporal/location boundaries; `policy.valuesets` contains boundary and adjudication-strategy values. `repository`, `authorisation` and `passport` contain their corresponding policy, request/decision and Passport information values, with outcome values in `authorisation.valuesets`. Central heartbeat messages were removed from shared Calliope information and placed in Themis Core.
- **Themis API:** `authorisation`, `context`, `facts`, `identity`, `passport`, `repository` and `vocabulary` are separate application-facing conceptual packages. The root is a documented umbrella. The API no longer contains snapshot-verification/trust-anchor, Satellite control-channel, occurrence-journal, mandatory-audit, control-signal or processing-permission contracts.
- **Themis Core:** `adjudication`, `composition` and `validation` group shared policy behavior; `encoding`, `signature`, `repository.factory`, `snapshot`, `passport`, `heartbeat` and `distribution` isolate internal representation, cryptographic verification and middleware responsibilities. `SnapshotSignaturePayload` remains package-private in `snapshot` so an internal signed-byte helper is not made public solely to cross a subordinate package boundary.
- **Themis Central:** `repository`, `passport` and `eligibility` separate durable repository and identity authority; `bootstrap`, `journal`, `audit`, `control`, `identity` and `distribution` isolate their distinct operational responsibilities. `DriverManagerDataSource` is test support only. The Bootstrap provisioner uses the actor-recording eligibility operation across these package boundaries; that one Central implementation method is public for this internal collaboration and is not part of `themis-api`.
- **Themis Satellite:** the module root contains registration and local authorisation entry points; `authority` contains local authority state and `distribution` contains the JGroups adapter.
- **Supporting files:** package-level educational documentation was added for the new conceptual and subordinate packages; `CalliopePackageBoundaryTest` now checks security-model dependencies; `ThemisApiPackageBoundaryTest` checks conceptual grouping, absent middleware packages and allowed dependencies; `AuthorisationDictionaryGenerator` renders the relocated Calliope imports; and `themis/README.md` documents the revised package map and API/internal boundary.

The inventory above identifies the moved types and package destinations; the existing Foundation report remains the source for unchanged implementation files, tests, and operational prerequisites. The accepted module graph remains Calliope → `themis-api` → `themis-core` → Central/Satellite. Calliope and `themis-api` remain infrastructure-independent; PostgreSQL remains Central-only; both Central and Satellite retain their authorised JGroups dependency.

## Engineering decisions

- Calliope's `security` and Themis API root packages now contain only package documentation; domain values and contracts live in cohesive subpackages.
- Snapshot verification, trust anchors, Satellite transport, the protected occurrence journal, Kleio audit boundary and Kybernetes control/permission boundaries are not application contracts. They remain implementation-facing contracts in Core or Central.
- Central's repository implementation remains cohesive under the repository concept rather than being split between generic `service` and `persistence` buckets. Passport and Role eligibility persistence live beside their owning concepts.
- `SnapshotSignaturePayload` remains package-private in `themis.core.snapshot`; moving this implementation helper to `snapshot.datatypes` would require widening access solely for cross-package use. No behavioral or wire-format change was made.
- The only widened Central method is the actor-recording bootstrap eligibility operation needed by the separate `bootstrap` package. This does not add a `themis-api` contract or change database behavior.

## Verification

All commands used JDK 21 from `/usr/lib/jvm/java-21-openjdk-amd64`.

| Command | Result |
| --- | --- |
| `mvn test -pl calliope,themis/themis-api -am -B` | PASS — 435 tests, zero failures/errors/skips; includes the 4-test Calliope boundary suite and 3-test Themis API boundary suite. |
| `mvn test -pl themis/themis-core -am -Dtest=AuthorisationDictionaryGeneratorTest -Dsurefire.failIfNoSpecifiedTests=false -B` | PASS — 3/3 tests; generated dictionary matches the checked-in source exactly, and typed request helpers remain compile-time constrained. |
| `mvn test -B` | PASS — all 52 reactor modules; 467 tests across 46 test-class reports, zero failures/errors/skips. |
| `mvn verify -pl themis/themis-central -am -B` | PASS — 470 tests across 49 test-class reports, zero failures/errors/skips, including 3 live Testcontainers scenarios. |

The live scenarios were `ThemisPostgresHaLiveIT` (primary plus synchronous standby, active Central services, revision coherence and failover), `KeycloakAuthenticationLiveIT` (real Keycloak OIDC authentication and Passport lifecycle), and `ThemisCentralSatelliteLiveIT` (Central/Satellite JGroups registration, snapshot activation and revocation path). Their fixture boundaries and the accepted Architecture 1.1.29 DR-6 qualifications remain exactly as recorded in the original Implementation Report; this refactor does not claim separate-process Central deployment or completion of downstream IU, Kleio, Kybernetes, Krites, FHIR/ACCESS or cross-language integration.

The first post-refactor full test attempt exposed stale package names in the dictionary source generator. The generator was corrected, the focused correspondence test passed, and both subsequent full unit and live integration runs passed. `git diff --check` returned no findings. Targeted package searches found no production classes left in the flat Calliope security or Themis API root packages, no generic Central `service`/`persistence` production packages, and no internal middleware imports from `themis-api`.

## Review status

The package correction is submitted for Solution Architect review. This report does not accept the implementation, complete the HCRL, allocate a software release, or resolve any outstanding DR-5/DR-6 qualifications. The pending HCRL records the correction and verification while preserving the prior implementation history.