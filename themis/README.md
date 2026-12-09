<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Themis Foundation

## Standing and scope

This module implements the Themis Foundation candidate for software increment
`software-0.0.0`, against accepted Architecture baseline `1.1.29` and the
Solution-Architect-accepted work specifications BL-0010/000.003 and
BL-0011/000.003. The implementation and software release are still pending
Solution Architect review and acceptance; this document does not accept either.
The Maven version remains `0.1.0-SNAPSHOT`. The root `architecture-release.json`
and Architecture release are unchanged.

The foundation provides generic policy representation and validation, complete
Role composition and local adjudication, canonical signed snapshots and
Passports, PostgreSQL revision/Passport storage, restricted bootstrap/recovery,
and JGroups Central/Satellite control transport. It does not implement the
internal responsibilities of Mnemosyne, Kleio, Kybernetes, Petasos or the
Logging service.

## Module ownership and dependencies

| Module | Responsibility | Dependencies |
| --- | --- | --- |
| `calliope` | Infrastructure-free Themis policy, Role, request, Passport, revision and snapshot values | JDK; existing Calliope model dependencies only |
| `themis-api` | Conceptual application contracts for authorisation, context, trusted facts, identity, Passport and repository management; generated release dictionary | JDK, Calliope |
| `themis-core` | Shared validation, Role composition, adjudication, canonical representation, signing/verification and internal control-channel contracts | JDK, Calliope, `themis-api` |
| `themis-central` | Authoritative PostgreSQL repository/Passport services, provider-independent OIDC verification, restricted bootstrap, protected occurrence journal and JGroups node | `themis-core`, PostgreSQL JDBC, JGroups |
| `themis-satellite` | Authorised registration, signed heartbeat/snapshot activation, local Passport verification and local PDP | `themis-core`, JGroups; no PostgreSQL dependency |

The dependency graph is acyclic: Calliope → `themis-api` → `themis-core` →
Central/Satellite. Keycloak is reached through the provider-independent
`IdentityEvidenceVerifier`; no Keycloak Java client dependency is used.

## Exposed contracts

The application-facing API defines `LocalAuthoriser` and
`GovernedOperationEnforcer`, provider-independent `IdentityEvidenceVerifier`,
`PolicyRepositoryManagement` and `PassportAuthority` contracts, registered
`AuthorisationContext` values, and trusted request-context/InformationUnit fact
contracts. The generated dictionary is in `themis.api.vocabulary`. Callers
enforce the complete grouped decision at their own operation boundary; only
`PERMIT` can execute a host action.

Snapshot verification and trust anchors, Satellite control messaging, occurrence
journalling, Kleio audit capture, Kybernetes control signals and processing
permission are internal Themis Core/Central collaboration boundaries. They are
not exposed as interchangeable API contracts and application developers do not
need to depend on their transport, cryptographic or persistence mechanisms.

## Package organization

| Module | Concept-oriented package responsibilities |
| --- | --- |
| `calliope` | `model.core.security.policy` holds concerns, privileges, items, profiles and Roles; `repository`, `authorisation` and `passport` hold their corresponding immutable information values. `datatypes` and `valuesets` subpackages contain boundary descriptors and closed vocabularies. |
| `themis-api` | `authorisation`, `context`, `facts`, `identity`, `passport`, `repository` and `vocabulary` separate application contracts and their concepts. The root package is an umbrella only. |
| `themis-core` | `adjudication`, `composition` and `validation` own shared policy behaviour; `encoding`, `signature`, `repository.factory`, `snapshot`, `passport` and `heartbeat` own internal representation and verification; `distribution` is the internal Satellite control mechanism. |
| `themis-central` | `repository`, `passport` and `eligibility` own authoritative persistence and lifecycle; `bootstrap`, `journal`, `audit`, `control`, `identity` and `distribution` isolate their distinct operational responsibilities. |
| `themis-satellite` | `authority` owns local authority state and `distribution` owns the JGroups adapter; the module root contains Satellite registration and the local authorisation entry point. |

Packages are not generic buckets for unrelated services or persistence classes.
Each groups one concept or cohesive implementation responsibility, while
internal middleware contracts remain separate from application-facing API.

The selected Passport names exactly one Role. A Role is the effective profile
composition root; ordinary profiles may nest but cannot contain a Role. An
item is one complete decision unit: alternative masks within a dimension are
OR, dimensions are AND, a complete concern and a complete privilege must both
match, complete additive items are OR, and all items in a non-empty request
must independently permit. Empty or unavailable facts are never wildcards.
Only explicit universal time/location boundaries execute in this increment;
constrained forms are retained but rejected as unsupported.

## Operational prerequisites

### Themis Central and PostgreSQL

Central requires a PostgreSQL role with schema/table DDL for first startup and
read/write access to the Themis policy, Passport, authority-epoch and Role
eligibility tables. Keep the primary and synchronous standby under a governed
HA manager; Themis uses a database row lock and expected-revision compare-and-set
against the shared active head, not local files or direct consumer SQL. The
store records operation IDs and reconciles retries against the committed
revision. A still-uncertain commit must be retried only with its original
operation ID.

`JdbcPolicyRepositoryStore.initialize()` and `JdbcPassportLedger.initialize()`
are idempotent schema setup calls. The deployment must run them only with the
approved Central database account. Role assignments are stored separately and
changing them advances the Passport authority epoch; existing Passports then
require renewal. First Role grants must come from the protected bootstrap
provisioning boundary or an authorised assignment operation.

### Production process assembly and management

The production entry point is `net.fhirfactory.harmonia.themis.central.launch.ThemisCentralApplication`.
Launch one JVM per Central with one explicit absolute properties-file argument. `CentralConfiguration`
rejects relative protected paths, unsupported key stores, malformed identities and missing or
group/world-readable secret files; its `toString()` redacts JDBC URLs and secrets. The required
configuration keys are `central.nodeId`, `central.clusterName`, `database.jdbcUrl`,
`database.username`, `database.passwordFile`, `transport.bindAddress`, `transport.bindPort`,
`transport.initialHosts`, `transport.allowedMemberHosts`, `transport.keyStore`,
`transport.keyStoreType`, `transport.passwordFile`, `transport.keyAlias`, `signing.keyStore`,
`signing.keyStoreType`, `signing.passwordFile`, `signing.keyAlias`, `identity.issuer`,
`identity.audience`, `identity.jwksUri`, `deploymentIdentity.keyId`,
`deploymentIdentity.publicKeyFile`, `journal.file`, `journal.hmacKeyFile`,
`bootstrap.policyFile`, `bootstrap.roleId`, `bootstrap.identityIds`,
`bootstrap.initialRepositoryFile`, `bootstrap.identityEvidenceFile`,
`bootstrap.initialRoleAssignments`,
`satellite.identityBindings`, `central.heartbeatIntervalMillis` and
`passport.maximumLifetimeSeconds`.

`themis-central` discovers exactly one `MandatoryAuditCapture` and one
`ProcessingPermissionSource` provider through `ServiceLoader`; the absence of
either withholds normal authority. The optional `ControlSignalSink` fallback
only records a safe local request and does not claim delivery to Kybernetes.
Management uses the fixed-prefix Core protocol through
`JGroupsCentralManagementClient` and unicast to a named Central. The manager's
JGroups physical host/port must be present in the authenticated member allowlist.
While a Central is locally operational, readiness requires a current Passport
and the governed `CentralStatus` operation. While withheld, status is available
only with a fresh Ed25519 `DeploymentIdentityAssertion` signed by the separate
deployment identity key and naming an identity in `bootstrap.identityIds`.

For a fresh empty store, also provide `bootstrap.initialRepositoryFile`,
`bootstrap.identityEvidenceFile` and one or more `bootstrap.initialRoleAssignments`
entries of the form `roleId=/absolute/path/to/identity-evidence`. The initial
repository and identity-evidence files must be owner-readable only. Central
uses the restricted `BootstrapOperationRequestFactory`, validates the complete
repository and identity, journals the initial load and each Role grant, and
completes Bootstrap only after all durable operations and processing permission
are established. The Bootstrap identity must be distinct from every target
identity. A retry of the same initial-load operation reconciles its exact
operation ID, actor and repository bytes without a second commit. When the
repository is already seeded, omit all three fresh-store properties; supplying
initial Role assignments against an existing repository fails closed.

This process assembly still requires positive `MandatoryAuditCapture` and
`ProcessingPermissionSource` providers before normal operations. Missing audit
capture or permission keeps local readiness held; an independent signed
deployment identity can query only the withheld status and cannot exercise
normal services.

### External identity

Configure the exact OIDC issuer, intended audience and JWKS URI from trusted
deployment configuration. Remote JWKS retrieval uses HTTPS, bounded response
and request times, RS256, issuer/audience checks, token expiry and signing-key
rotation refresh. HTTP JWKS is accepted only for loopback integration tests.
Do not pass provider claims as Role assignments: Central separately checks
current Role eligibility in the governed repository/assignment store.

### JGroups Central/Satellite

Configure the same cluster name, TCP discovery host list, authenticated member
allowlist, protected JCEKS keystore, alias and keystore password for every
Central and Satellite node. The channel stack uses `FixedMembershipToken` and
`SYM_ENCRYPT` with AES; addresses must match the effective JGroups physical
host/port. Do not place the keystore or passwords in source control, logs or
unprotected configuration. Test-only keystores are generated with ephemeral
keys and owner-only permissions.

Satellite must be provisioned with the trusted Central node IDs, signing-key
trust anchors, heartbeat interval/maximum disconnected-operation bound,
registration identity evidence, polling interval and host-owned registered
authorisation contexts. Satellite starts blocked/unregistered, and activates
only a complete verified snapshot matching the latest signed revision and
currency heartbeat. A newer revision, stale/invalid heartbeat, revocation,
unknown key or expired disconnected bound withholds local operation. Local
decisions do not call Central.

### Trusted facts, audit, controls and recovery

The receiving host must supply an authoritative context-facts source and an
exact-revision `TrustedInformationUnitFacts` source. The request and generated
dictionary alone do not authenticate IU facts. IU-less/pre-persistence facts,
cross-release mask migration, clinical vocabulary correspondence and
Themis-Krites metadata transitions remain governed obligations; absent a
verified source, decisions fail closed.

Normal operations requiring audit depend on a positive confirmation from the
Kleio `MandatoryAuditCapture` integration port. The protected Themis occurrence
journal is separate source evidence for essential bootstrap/recovery only; it
is not an authoritative Kleio `AuditEvent`. Kybernetes owns control-signal
distribution, automatic clearance and processing-permission authority. Themis
requests holds/halts and reads `ProcessingPermissionSource`, but does not
implement those downstream lifecycles here.

The bootstrap policy, eligible deployment identities, signing material and
HMAC key must be provisioned outside PostgreSQL under a protected deployment
boundary. The occurrence journal requires a 32–128 byte secret, an owner-only
POSIX directory/file, and durable storage. Its hash-chain/HMAC failure blocks
bootstrap/recovery and requests `SYSTEM_HALT`; normal `OPERATIONAL` state
disables the Bootstrap Role.

## Build and verification

Run the unit/component suite with JDK 21:

```bash
mvn test -pl themis/themis-core -am
mvn test -pl themis/themis-satellite -am
mvn test -pl themis/themis-central -am
```

The Central live tests run under Failsafe and require Docker:

```bash
mvn verify -pl themis/themis-central -am -Dit.test=ThemisPostgresHaLiveIT
mvn verify -pl themis/themis-central -am -Dit.test=KeycloakAuthenticationLiveIT
mvn verify -pl themis/themis-central -am -Dit.test=ThemisCentralSatelliteLiveIT
mvn verify -pl themis/themis-central -am -Dit.test=CentralProcessPlanLiveIT
```

The first live scenario provisions a primary plus synchronous streaming standby,
tests two concurrently active Central service instances, confirms revision
coherence, promotes the standby and verifies retained state. The second runs
Keycloak 26 with its own PostgreSQL container and performs a real OIDC password
flow, signed-token validation and Passport lifecycle using a controlled initial
Role-eligibility fixture. The third runs two JGroups Central nodes and a
Satellite against PostgreSQL, exercises signed registration/snapshot/revision
activation and Passport revocation; its registration/operation-fact adapters
are controlled fixtures, not completed downstream identity or IU integration.
The tests are bounded by Maven Failsafe and Testcontainers startup limits.

## Qualifications and deferred integration

The implementation candidate is not an accepted software release. The exact
Solution Architect qualifications in Architecture HCRL `1.1.29/001` DR-6
remain in force. In particular, live consumer-side IU metadata production,
Kleio audit import/reconciliation, Kybernetes partition/freshness/rejoin and
clearance behavior, cross-language Audit Satellite participation, and
production FHIR/terminology correspondence have not been established by the
controlled fixtures here. `ACCESS` is a Themis-native Topic; mapping it to
FHIR REST, CRUD, Petasos or other transport operations remains explicitly
unresolved. See the implementation Report and pending HCRL
`software-0.0.0/001` DR-5/DR-10 for exact evidence and dispositions requested.