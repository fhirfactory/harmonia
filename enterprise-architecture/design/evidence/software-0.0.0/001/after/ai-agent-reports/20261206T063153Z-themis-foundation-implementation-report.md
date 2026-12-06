Report-Produced-At: 2026-12-06T06:31:53.480Z

Event source: Junie session `session-261206-103646-o36v`, `SessionA2uxEvent.timestampMs` `1796538713480`; completed `FileChangesBlockUpdatedEvent` step `68b521cb-b592-4781-9d0b-a97abe38b85d`. The Report was emitted under a provisional name and then renamed to this event-derived UTC prefix as provenance maintenance.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Themis Foundation implementation report

**Increment / iteration** · `software-0.0.0/001`  
**Architecture baseline** · `1.1.29`  
**Accepted work specifications** · [BL-0010 revision 000.003][bl0010] · [BL-0011 revision 000.003][bl0011]  
**Task** · [Implementation commencement][task]  
**Pending Decision Review** · [HCRL software-0.0.0/001 DR-2, DR-3 and DR-10][hcrl]  
**Standing** · Implementation candidate submitted for Solution Architect review; neither the implementation nor the software release is accepted by this Report. No Git commit, push or merge was performed or authorised.

[hcrl]: ../../../../../review/software-0.0.0/hcrl-software-0.0.0-001.pending.md
[task]: ../../before/ai-agent-tasks/20261206T020823Z-themis-foundation-implementation-commencement-task.md
[bl0010]: ../../../../../../../docs/backlog/BacklogItem-0010-Themis-Policy-Repository-Framework.v000.003.md
[bl0011]: ../../../../../../../docs/backlog/BacklogItem-0011-Themis-Policy-Vocabulary.v000.003.md
[agents]: ../../../../../../../AGENTS.md
[readme]: ../../../../../../../themis/README.md
[software-praxis]: ../../../../../../../enterprise-architecture/governance/software-development-praxis.md
[implementation-guide]: ../../../../../../../docs/implementation/Harmonia-Implementation-Guide-Philosophy.md
[architecture-release]: ../../../../../../../architecture-release.json

## 1. Authority and scope applied

The Solution Architect accepted BL-0010/000.003 and BL-0011/000.003 for
implementation at `2026-12-06T02:08:23.735Z`; the exact operative instruction is
retained in the linked Task. The implementation uses the approved module
ownership in HCRL DR-8/DR-9: Calliope values → `themis-api` contracts → shared
`themis-core` → separate `themis-central` and `themis-satellite`. Central alone
owns PostgreSQL; both Central and Satellite use JGroups. Keycloak remains an
external OIDC provider behind provider-independent Java integration.

No Architectural Axiom, accepted Architecture 1.1.29 contract, backlog scope,
software roadmap, root release identity or Maven release version was changed.
`architecture-release.json` remains at the accepted `1.1.29`; Maven remains
`0.1.0-SNAPSHOT`. The work stops at candidate review and leaves the pending HCRL
open. The repository-wide implementation and review requirements in
[Software Development Praxis][software-praxis] and the
[Implementation Guide][implementation-guide] were applied.

## 2. Implementation outcomes

### Calliope and Themis API

- Added immutable infrastructure-independent values for policy envelopes,
  concern/privilege items, ordinary profiles, the single-Role composition root,
  named policy content, exact IU request facts, explicit decision outcomes,
  Passport claims, and signed Passport/snapshot/heartbeat envelopes.
- Time and location boundaries require explicit `UNIVERSAL` or `CONSTRAINED`
  forms. Constrained values are retained opaquely and rejected for R1/R2
  adjudication; no unsupported boundary semantics were invented.
- Added provider-neutral contracts for identity evidence, local authorisation,
  registered checks, repository management, Passport authority, snapshot
  verification, trusted IU/request facts, mandatory audit, control signals,
  processing permission, occurrence journalling and Satellite control transport.
- `VerifiedIdentity` derives an opaque provider-qualified SHA-256 identity key;
  its diagnostic `toString()` redacts the subject. Callers cannot supply a
  security-requirement set as trusted evidence without the injected source
  verifying it.

### Themis Core

- Implemented safe repository validation for completeness, IDs/references,
  Role containment, profile cycles, empty complete items, unsupported blocking
  strategy and unsupported constrained boundaries.
- Implemented stable acyclic Role composition and complete-item adjudication:
  OR within selector alternatives, AND between dimensions, one complete concern
  plus one complete privilege, per-request-item AND, and fail-closed grouped
  outcomes. Unsupported policy never silently becomes an additive grant.
- Implemented exact-revision IU binding, version-aware requirement comparison,
  distinct verified-empty/unavailable facts, registered-context checking and
  trusted host-fact comparison. Missing IU revision or untrusted facts cannot
  become a wildcard.
- Added a bounded JDK-only canonical JSON parser/writer, strict repository and
  Passport codecs, SHA-256 revision digests, Ed25519 snapshot/Passport/heartbeat
  signatures, key-ID trust rotation and time/revocation verification.
- Added the BL-0011 definition loader and deterministic source generator. The
  generated dictionary is byte-for-byte checked against the source in Calliope
  and Themis API types; an incompatible helper call fails Java compilation.

### Themis Central

- Added the PostgreSQL revision/head store with row-locked expected-revision
  compare-and-set, complete canonical revisions, digest checks, idempotency IDs
  and uncertain-commit reconciliation. A repeatable-read snapshot reader binds
  the repository head and Passport currency/revocation state for signed
  heartbeats.
- Added durable Passport/Role eligibility tables, per-Passport revocation,
  authority-epoch invalidation, issue/renew/self-revoke service logic, and a
  policy-gated role assignment/withdrawal service. The latter requires confirmed
  audit capture before mutation and captures completion afterwards; unresolved
  post-commit evidence is exposed as an explicit outcome and requests
  `HOLD_GLOBAL`.
- Added provider-independent OIDC RS256 verification using bounded HTTPS JWKS
  retrieval, exact issuer/audience checks, signature, `exp`/`nbf`/`iat`, and
  signing-key refresh. No Keycloak SDK or provider DTO is linked into the
  implementation.
- Added a restricted Bootstrap/Recovery state machine, first repository load
  path, first Role-eligibility provisioner, and a separate protected append-only
  occurrence journal with owner-only POSIX custody, file/process locks,
  sequence/hash chaining, HMAC verification, capacity bounds and forced writes.
  Journal evidence is not represented as a Kleio `AuditEvent`.
- Added an encrypted/authenticated JGroups Central endpoint for authorized
  registration, heartbeat, digest-aware full-snapshot polling and active/active
  nodes sharing one PostgreSQL authority.

### Themis Satellite and vocabulary

- Added the independent `themis-satellite` Maven module. Satellite begins
  `UNREGISTERED`, uses signed current heartbeats and complete signed snapshots,
  rejects rollback/conflicting revisions and stale/revoked Passports, and blocks
  after the configured disconnected-use bound. The local PDP invokes the shared
  Core adjudicator without Central calls per decision.
- Added a scheduled registration/polling agent and encrypted/authenticated
  JGroups TCP adapter using `FixedMembershipToken` and `SYM_ENCRYPT`; Satellite
  has no PostgreSQL dependency.
- Added the release-attributed BL-0011 JSON source and generated
  `AuthorisationDictionary` for a synthetic, bounded FHIR R4-informed Patient
  content-schema example. `ACCESS` and `CHANGE` are Themis-native Topic values.
  The generated source explicitly states that no REST, CRUD, Petasos or other
  external operation correspondence is established.

### Documentation

Added [Themis Foundation operational documentation][readme] covering module
boundaries, exposed contracts, configuration and security prerequisites, test
commands, and unresolved downstream integration responsibilities.

## 3. Verification evidence

### Unit and solution-wide build/test

Environment: Linux, OpenJDK `21.0.13.1`, Maven `3.9.12`, Docker `29.1.3`,
Testcontainers `2.0.5`, PostgreSQL `16.5`, Keycloak `26.0.0`.

| Command | Outcome | Evidence |
| --- | --- | --- |
| `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 PATH=/usr/lib/jvm/java-21-openjdk-amd64/bin:$PATH timeout 600s mvn test -B` | PASS | Full 52-module Maven reactor, 463 tests across 45 test reports, exit code 0, 0 failures/errors/skips. |
| `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 PATH=/usr/lib/jvm/java-21-openjdk-amd64/bin:$PATH timeout 600s mvn verify -pl themis/themis-central -am -B` | PASS | Seven-module reactor. 463 unit/component tests: Calliope 429; Themis API 2; Themis Core 22; Themis Satellite 2; Themis Central 8. Failsafe: 3 live integration tests, 0 failures, 0 errors, 0 skips. |

The Core tests cover positive/negative complete-item paths, split concerns,
privileges and labels, nested ordinary-profile resolution, Role containment,
cycles and non-borrowing between Roles, exact IU revision and requirement
mismatch, unavailable versus verified empty facts, invalid/empty requests,
unsupported blocking policy, grouped mixed outcomes, canonical
round-trip/duplicate-key and size limits, signature/trust rotation, Passport
time/revocation, dictionary correspondence and compile-time type rejection. API
tests prove host actions are withheld for every non-permit.
Satellite tests prove local permit, heartbeat expiry, revision block/recovery,
Passport revocation and no Central-per-decision path.

### Live infrastructure

| Live test | Actual infrastructure and observed outcome | Fixture boundary / qualification |
| --- | --- | --- |
| `KeycloakAuthenticationLiveIT` | Keycloak 26 authenticated an OIDC ID token; the provider-independent RS256/JWKS verifier accepted the configured issuer/audience. The Central Passport service issued, renewed and revoked signed Passports against a separate live PostgreSQL database; expiry/revocation state and an unassigned Role were checked. | The initial identity-to-Role assignment was inserted as protected bootstrap test data. Identity provider claims do not grant the Role. This is not a production Keycloak deployment configuration. |
| `ThemisPostgresHaLiveIT` | PostgreSQL primary plus a real physical streaming standby reached `sync_state='sync'`; concurrent Central service instances shared the head, one stale expected revision was rejected, retry reconciliation used the same operation ID, and the standby was promoted after primary loss. Revision/Passport state survived promotion. Bootstrap initial load, source journal, first Role provision, authorised Role grant/withdrawal and epoch invalidation were exercised. | The two service instances use separate pools in one JVM, not separate deployed processes. Trusted operation-fact and mandatory audit sources are controlled fixtures; no live Mneme/Mnemosyne, Krites or Kleio consumer was connected. |
| `ThemisCentralSatelliteLiveIT` | Two Central JGroups nodes, a Satellite, and live PostgreSQL exchanged authenticated/encrypted control messages, registered the Satellite, activated full signed snapshots, propagated a BL-0011-sourced repository revision and Passport revocation, and changed a generated-dictionary `CHANGE` request from DENY to PERMIT after activation. Bootstrap loaded the BL-0011 repository through the restricted API and journal. | Central registration identity/policy sources, exact IU/context producers, and management-operation authorizer/audit capture are fixtures. The two Central nodes run in one JVM; the separate HA test exercises primary/standby failover. |

The independent `JGroupsControlChannelTest` also passes using two JGroups TCP
channels, `FixedMembershipToken`, a shared test keystore and `SYM_ENCRYPT`.
Testcontainers emitted a Docker registry-auth lookup notice because no Docker
credentials were configured; public image pulls succeeded and all live tests
completed. The initial JGroups member-discovery delay is expected before the
second member joins; the bounded test passed.

### BL-0010 AC-1–AC-9 and BL-0011 AC-1–AC-5 correspondence

| Item | Status | Evidence / qualification |
| --- | --- | --- |
| BL-0010 AC-1 | PASS with qualification | Live Keycloak ID-token verification and Central Passport issue/renew/revoke; durable Role eligibility and selected-role enforcement. Initial eligibility is test bootstrap data, not a live administrative enrollment flow. |
| BL-0010 AC-2 | PASS | Complete-item, all-dimensions, split concern/privilege/label, unsupported blocking, empty request and grouped mixed outcomes in `ThemisPolicyCoreTest`. |
| BL-0010 AC-3 | PASS with qualification | Exact reference/revision, version-aware security requirement sets, mismatch and unavailable/empty facts; fixture producers only, no live IU consumer binding. |
| BL-0010 AC-4 | PASS | Registered-context and host-operation enforcer tests; non-permit prevents side effects and preserves outcome reasons. |
| BL-0010 AC-5 | PASS with qualification | Live two-Central service contention against a synchronous HA pair, CAS/retry reconciliation and primary-loss promotion. Central service objects run in one JVM; no separate process deployment was exercised. |
| BL-0010 AC-6 | PASS with qualification | Live dual-Central JGroups/Satellite signed registration, heartbeat and snapshot activation; fixture registration/fact policy and no separate JVM deployment. |
| BL-0010 AC-7 | PASS with qualification | Live OIDC-backed Passport lifecycle, durable revocation, Role-eligibility withdrawal/epoch invalidation, Satellite known revocation and unchanged-policy behavior. Post-commit Kleio capture is represented by a confirming test port, not live Kleio. |
| BL-0010 AC-8 | PASS with qualification | Restricted Bootstrap Role, live initial repository load, operation confinement after OPERATIONAL, and withheld recovery permission tests. Recovery after loss of both HA members and live downstream restoration remain deferred. |
| BL-0010 AC-9 | PASS with qualification | Protected source journal, restart replay, tamper/wrong-key/incomplete-write rejection, journal-failure SYSTEM_HALT and before/after Bootstrap occurrences. The journal is not Kleio audit evidence; no live Kleio import was exercised. |
| BL-0011 AC-1 | PARTIAL / Solution Architect disposition required | Release-owned versioned Topic inventory and FHIR R4 Patient schema are generated. External `ACCESS`/`CHANGE` to REST/CRUD/transport and approved FHIR terminology/label meaning remain explicitly unresolved; no such mapping was invented. |
| BL-0011 AC-2 | PASS with qualification | Generator output matches checked-in dictionary; generated/direct Access requests produce equal decisions; generated Change remains distinct; incompatible Java helper types fail compilation. External correspondence remains unresolved. |
| BL-0011 AC-3 | PASS with qualification | Initial dictionary content is bootstrapped, loaded and validated; a subsequent definition changes the activated revision and targeted decision. Exact IU/context producers are controlled fixtures. |
| BL-0011 AC-4 | PASS with qualification | Positive and negative complete-item, version and trust paths are tested. FHIR R4 informs the example schema; no terminology/consent or external operation semantics are asserted. |
| BL-0011 AC-5 | PASS | Bootstrap Role and deployment eligibility are separate from operational vocabulary; the generated release dictionary carries no Bootstrap or Passport-issuance authority. |

## 4. Carried obligations and unresolved matters

The following are not silently resolved by this candidate and require the
dispositions/ownership specified by Architecture HCRL 1.1.29/001 DR-6 and the
software HCRL:

- Live exact-revision IU security metadata and trusted context producers in the
  actual Mneme/Mnemosyne/consumer path, including pre-persistence and IU-less
  boundaries; test fact providers are fixtures.
- Themis-Krites adjudication of additions, reductions and replacements, the
  accepted Topic/TopicMask migrations, release vocabulary correspondence, and
  approved FHIR resource/label/consent semantics. `ACCESS` and `CHANGE` remain
  Themis-native terms with explicitly unresolved external mappings.
- Production Kleio authoritative capture/import/reconciliation and Kybernetes
  global hold/halt distribution, automatic clearance, processing-permission,
  partition/freshness/rejoin behavior. SPI/controlled fixture evidence is not
  downstream integration evidence.
- Cross-language Audit Satellite participation, deployment-specific JGroups
  membership/key distribution and production network verification, loss of both
  PostgreSQL HA members, and restoration from independently verified backup.
- The candidate's final Architecture Review/Solution Architect disposition,
  completion of applicable Minutiae treatment, and acceptance of the integrated
  software implementation/release.

No Architecture or software release increment was allocated. `architecture-release.json`
is unchanged at `1.1.29`; all Themis Maven modules remain `0.1.0-SNAPSHOT`.
No commit, push, merge or deployment was performed. The pending HCRL remains the
authoritative decision record.

## 5. Changed-file inventory

The final working-tree candidate contains 171 paths, including this Report and
the later `BootstrapRoleEligibilityUncertainException.java` fail-closed result
type added during implementation review. The inventory includes accepted
administrative/provenance work for this same `software-0.0.0/001` iteration as
well as implementation files; it does not imply acceptance of the earlier
pending HCRL or of this software candidate.

- `AGENTS.md`
- `calliope/src/main/java/net/fhirfactory/harmonia/model/core/security/`: `AuthorisationConcern.java`, `AuthorisationDecision.java`, `AuthorisationPrivilege.java`, `AuthorisationProfile.java`, `AuthorisationProfileItem.java`, `AuthorisationProfileItemAdjudicationStrategy.java`, `AuthorisationRequest.java`, `AuthorisationRequestItem.java`, `BoundaryKind.java`, `CentralAuthorityHeartbeat.java`, `DecisionOutcome.java`, `GroupedAuthorisationDecision.java`, `LocationBoundary.java`, `NamedPolicy.java`, `Passport.java`, `PolicyRepositoryContent.java`, `ReasonCode.java`, `RepositoryRevision.java`, `Role.java`, `SecurityContext.java`, `SignedCentralHeartbeat.java`, `SignedPassport.java`, `SignedSnapshot.java`, `TemporalBoundary.java`, `package-info.java`; test: `calliope/src/test/java/net/fhirfactory/harmonia/model/core/security/ThemisSecurityModelTest.java`.
- `docs/backlog/`: `BacklogItem-0010-Themis-Policy-Repository-Framework.v000.003.md`, `BacklogItem-0011-Themis-Policy-Vocabulary.v000.003.md`; `docs/implementation/`: `harmonia-software-delivery-roadmap.md`, `harmonia-themis-foundation-roadmap-proposal.md`.
- `enterprise-architecture/design/evidence/software-0.0.0/001/before/ai-agent-tasks/`: `20261205T233733Z-themis-foundation-implementation-assignment-task.md`, `20261205T234348Z-themis-foundation-authority-disposition-task.md`, `20261206T000202Z-themis-module-ownership-direction-task.md`, `20261206T000543Z-themis-module-dependency-disposition-task.md`, `20261206T015942Z-themis-foundation-governance-finalisation-task.md`, `20261206T020823Z-themis-foundation-implementation-commencement-task.md`.
- `enterprise-architecture/design/evidence/software-0.0.0/001/after/ai-agent-reports/`: `20261205T235701Z-themis-foundation-authority-assessment-report.md`, `20261206T001001Z-themis-module-ownership-report.md`, `20261206T020422Z-themis-foundation-governance-finalisation-report.md`.
- `enterprise-architecture/design/review/software-0.0.0/hcrl-software-0.0.0-001.pending.md`.
- `themis/pom.xml`, `themis/README.md`.
- `themis/themis-api/pom.xml`; `themis/themis-api/src/main/java/net/fhirfactory/harmonia/themis/api/`: `AuthorisationContext.java`, `AuthorisationContextFactsSource.java`, `AuthorisationContextRegistry.java`, `ControlSignal.java`, `ControlSignalSink.java`, `FactsStatus.java`, `GovernedOperationEnforcer.java`, `IdentityEvidenceVerifier.java`, `IdentityVerificationException.java`, `InformationUnitFacts.java`, `JournalException.java`, `LocalAuthoriser.java`, `MandatoryAuditCapture.java`, `Occurrence.java`, `OccurrenceJournal.java`, `OperationNotPermittedException.java`, `PassportAuthority.java`, `PassportCurrency.java`, `PassportCurrencyStatus.java`, `PolicyRepositoryManagement.java`, `ProcessingPermissionSource.java`, `RequestContextFacts.java`, `SatelliteControlChannel.java`, `SnapshotVerificationException.java`, `SnapshotVerifier.java`, `TrustAnchors.java`, `TrustedInformationUnitFacts.java`, `TrustedRequestContextFactsProvider.java`, `VerifiedIdentity.java`, `package-info.java`; vocabulary: `AuthorisationDictionary.java`, `themis-foundation-vocabulary.json`; test: `GovernedOperationEnforcerTest.java`.
- `themis/themis-core/pom.xml`; `themis/themis-core/src/main/java/net/fhirfactory/harmonia/themis/core/codec/`: `CanonicalJsonCodec.java`, `CentralHeartbeatCodec.java`, `PassportCodec.java`, `PolicyRepositoryCodec.java`; `context/`: `InMemoryAuthorisationContextRegistry.java`, `RegisteredRequestContextFactsProvider.java`; `crypto/`: `CentralHeartbeatSigner.java`, `CentralHeartbeatVerifier.java`, `CryptographicSnapshotVerifier.java`, `Ed25519SignatureService.java`, `HeartbeatVerificationResult.java`, `HeartbeatVerificationStatus.java`, `PassportSigner.java`, `PassportVerificationResult.java`, `PassportVerificationStatus.java`, `PassportVerifier.java`, `SnapshotSignaturePayload.java`, `SnapshotSigner.java`; `policy/`: `CompleteItemAdjudicator.java`, `ItemEvaluation.java`, `PolicyAdjudicator.java`, `PolicyValidationIssue.java`, `PolicyValidationResult.java`, `PolicyValidator.java`, `RequestValidationResult.java`, `RequestValidator.java`, `RoleCompositionResolver.java`; `transport/`: `JGroupsTransportConfiguration.java`, `SatelliteControlMessage.java`, `SatelliteControlMessageCodec.java`; `vocabulary/`: `AuthorisationDictionaryGenerator.java`; tests: `codec/PolicyRepositoryCodecTest.java`, `context/RegisteredRequestContextFactsProviderTest.java`, `crypto/CryptographicAuthorityTest.java`, `policy/ThemisPolicyCoreTest.java`, `vocabulary/AuthorisationDictionaryGeneratorTest.java`.
- `themis/themis-satellite/pom.xml`; `themis/themis-satellite/src/main/java/net/fhirfactory/harmonia/themis/satellite/`: `AuthorityState.java`, `JGroupsSatelliteControlChannel.java`, `LocalPolicyAuthority.java`, `SatelliteAgent.java`, `SatelliteAuthorityState.java`, `SatelliteLocalAuthoriser.java`; test: `SatelliteAuthorityStateTest.java`.
- `themis/themis-central/pom.xml`; `themis/themis-central/src/main/java/net/fhirfactory/harmonia/themis/central/bootstrap/`: `BootstrapAuthority.java`, `BootstrapAuthorizationResult.java`, `BootstrapOutcomeUncertainException.java`, `BootstrapRoleEligibilityUncertainException.java`, `BootstrapState.java`, `FileOccurrenceJournal.java`, `ThemisBootstrapRepositoryLoader.java`; `cluster/JGroupsCentralNode.java`; `identity/OidcJwtVerifier.java`; `persistence/`: `AuthorityCurrencySnapshot.java`, `BootstrapRoleEligibilityProvisioner.java`, `CentralAuthoritySnapshotReader.java`, `CentralAuthorityStateSnapshot.java`, `ConcurrentRevisionException.java`, `DriverManagerDataSource.java`, `IdentityRoleAssignmentService.java`, `JdbcCentralAuthoritySnapshotReader.java`, `JdbcIdentityRoleEligibility.java`, `JdbcPassportLedger.java`, `JdbcPolicyRepositoryStore.java`, `OperationIdConflictException.java`, `PassportLedger.java`, `PassportLedgerException.java`, `PolicyRepositoryStore.java`, `PolicyRepositoryStoreException.java`, `RepositoryCommitUncertainException.java`, `RoleAssignmentAuditUnconfirmedException.java`, `StoredPolicyRevision.java`; `service/`: `CentralAccessDeniedException.java`, `IdentityRoleEligibility.java`, `PassportAuditUnconfirmedException.java`, `PassportService.java`, `PolicyBasedRepositoryOperationAuthorizer.java`, `PolicyRepositoryManagementService.java`, `RepositoryAuditUnconfirmedException.java`, `RepositoryOperation.java`, `RepositoryOperationAuthorizer.java`, `RepositoryOperationRequestFactory.java`, `SatelliteRegistrationAuthorizer.java`; tests: `bootstrap/BootstrapAuthorityTest.java`, `bootstrap/FileOccurrenceJournalTest.java`, `cluster/JGroupsControlChannelTest.java`, `cluster/ThemisCentralSatelliteLiveIT.java`, `identity/KeycloakAuthenticationLiveIT.java`, `identity/OidcJwtVerifierTest.java`, `persistence/ThemisPostgresHaLiveIT.java`; test resource: `src/test/resources/keycloak/themis-live-realm.json`.
- `enterprise-architecture/design/evidence/software-0.0.0/001/after/ai-agent-reports/20261206T063153Z-themis-foundation-implementation-report.md` (this Report).

Root `pom.xml` and
`architecture-release.json` are unchanged. No file under `.junie/` was modified.

## 6. Post-emission checks and provenance

The original `Report-Produced-At` above is preserved. Any subsequent mechanical
verification or amendment is recorded separately and does not replace that
production event timestamp. The full `git diff --check` reports the two trailing
spaces on modified roadmap line 7, retained as the existing Markdown hard-break
formatting; no extra roadmap edit was made.

**Prior amendment** · `2026-12-06T06:33:39.443Z`, Junie session
`session-261206-103646-o36v`, `FileChangesBlockUpdatedEvent`
`3e572c03-23fc-4307-abff-bd198694e2a3`. It derived the production timestamp and
sortable filename prefix from the completed Report-emission event and synchronized
the HCRL link. The original `Report-Produced-At` was preserved. This later
amendment synchronized the production timestamp and HCRL link while preserving
the original Report-production time.

**Final implementation-evidence amendment** · `Amendment-At: 2026-12-06T09:53:41.985Z`.
Event source: Junie session `session-261206-103646-o36v`, completed
`FileChangesBlockUpdatedEvent` `ee37d690-29f3-4ac8-9961-8436270e0e57`. This
amendment records the final test count, expanded AC correspondence, final
171-path inventory and Bootstrap Role eligibility provisioner.
`Report-Produced-At` above remains the original production event timestamp.

**Inventory correction amendment** · `Amendment-At: 2026-12-06T10:06:23.247Z`.
Event source: Junie session `session-261206-103646-o36v`, completed
`FileChangesBlockUpdatedEvent` `28bcf551-f6bc-4a73-bb2b-3414c5f1a92b`. The exact
Report path is listed once in the changed-file inventory; no implementation or
verification outcome was changed. The original production and previous
amendment timestamps remain unchanged.

**Final verification tally amendment** · `Amendment-At: 2026-12-06T10:14:23.585Z`.
Event source: Junie session `session-261206-103646-o36v`, completed
`FileChangesBlockUpdatedEvent` `75d26011-6ed4-47f8-81df-4373750b5522`. This
amendment provisionally recorded the full 52-module result as 926 tests across
50 reports; the Themis-relevant reactor remains 463 unit/component tests plus
three live Failsafe tests. The final changed-file inventory remains 171 paths.
`Report-Produced-At` and prior amendment timestamps are unchanged.

**Subsequent test-count correction** · `Amendment-At: 2026-12-06T10:37:45.997Z`.
Event source: Junie session `session-261206-103646-o36v`, completed
`FileChangesBlockUpdatedEvent` `2900f652-7dcc-4776-8306-a8fdd70607c5`.
Re-parsing the actual full-root Surefire output identifies 45 test reports and
463 tests, with 0 failures, errors or skips. This correction supersedes only the
provisional root-suite count in the `10:14:23.585Z` amendment; the seven-module
Themis verification remains 463 unit/component tests plus 3 live Failsafe tests.
The original production and earlier amendment timestamps remain unchanged.

**Final mechanical verification amendment** · `Amendment-At: 2026-12-06T10:53:20.869Z`.
Event source: Junie session `session-261206-103646-o36v`, completed
`FileChangesBlockUpdatedEvent` `46a81c97-f440-49d7-a265-35504ff9c4d4`. The
evidence-layout check returned PASS for 10 Task/Report records with no
errors/unresolved findings; the bounded local-link scan returned PASS for 202
relative links and 67 fragments across 17 documents. `git status
--short --untracked-files=all` contained 171 paths; root `pom.xml` and
`architecture-release.json` were unchanged. The final `git diff --check` finding
remains only the two pre-existing Markdown hard-break spaces on roadmap line 7.
These mechanical checks do not constitute HCRL acceptance or resolve the
qualifications in §4.