<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

Report-Produced-At: 2026-12-13T04:15:43Z

Task: [BL-0013 implementation assignment](../../before/ai-agent-tasks/unresolved-bl-0013-implementation-assignment.md) (Task-Issued-At UNRESOLVED).

# BL-0013 Kybernetes Control Plane — Implementation Report (Candidate 001)

**Standing** · Engineering report for an implementation candidate. This is not software acceptance. Candidate 001 is a
**partial candidate**: the core Control Plane is implemented and verified by component tests and live single-node
PostgreSQL tests, but several mandatory live/system verifications have not been executed (see §6). It is submitted for
independent review and Solution Architect disposition.

## 1. Source correspondence

| Item | Value |
| --- | --- |
| Branch | `feature/BL-0013-kybernetes-control-plane-initial-implementation` |
| Baseline HEAD | `a8a4436a83f05727d61859a57ed8a4223dc03f69` (unchanged; nothing staged or committed) |
| Working-tree delta | `pom.xml` (adds `<module>kybernetes</module>`), new `kybernetes/` (84 files) |
| Candidate patch | [`20261213T041534Z-bl-0013-candidate-001.patch`](../20261213T041534Z-bl-0013-candidate-001.patch) |
| Patch SHA-256 | `2f90b07f65343e0abd92a6ae832fd14073a46f7ed2fbd134c7f808e48ea751b1` |
| Environment | Linux, OpenJDK 21 (`/usr/lib/jvm/java-21-openjdk-amd64`), Maven, Docker/Testcontainers `postgres:16.5` |

Governing inputs: Architecture 1.1.42 (HCRL 1.1.42/001 complete), BL-0013 revision 000.004, Kybernetes Test Plan revision
000.003 (accepted for this assignment by explicit Solution Architect selection recorded in the Task), Software Development
Praxis, Implementation Guide.

## 2. Implemented capabilities

**Modules** (Maven, acyclic): `kybernetes-api` → Calliope, `themis-api`; `kybernetes-agent` → api, Themis, JGroups;
`kybernetes-central` → api, Themis, JGroups, PostgreSQL JDBC. No Paradeigma, Ponos, Petasos, Kleio or Mneme dependency.

### CP-1 — State representations and distributed consistency

- Immutable domain contracts: Calliope `SoftwareComponentInstanceReference` + Central-assigned incarnation
  (`ComponentIdentity`), freshness-bounded `ComponentObservation`, `CurrentStateSnapshot` with explicit authority lease,
  `PermissionGrant` bound to exact incarnation, target revision and control epoch.
- PostgreSQL authority (`kybernetes-central/.../repository`): writer selection rejecting endpoints in recovery
  (`AuthoritativePostgres`); immutable target revisions with SHA-256 integrity; idempotent operation reservation with
  lock-and-resolve of lost commit responses; registration/heartbeat/observation/deregistration with monotonically advancing
  incarnations, stale-observation rejection and no resurrection from history; state and control epochs.
- `ControlPlaneSnapshotReader` reads target, control state and Current-State in one repeatable-read transaction.
- `StateCache`: per-Central disposable projection; refuses older epochs, expires with the authority lease, is never a source
  of authority. JGroups (`JGroupsCentralMesh`, existing encrypted/authenticated stack, fixed membership) carries only
  non-authoritative invalidation notices; receivers re-read PostgreSQL.
- `KybernetesCentralEngine` assembles two-member active/active engines (settings require exactly two Central IDs) with
  periodic reconciliation, peer-notice refresh and HTTPS/JGroups lifecycle.

### CP-2 — Synkrisis reconciliation

- Hardened XML target (`operational-target-state.xsd`, `TargetXmlCodec`): DTD/external entities disabled, 1 MiB bound,
  schema plus semantic validation (unique requirement IDs, complete acyclic declared dependencies; nothing inferred).
  Requirement identity is distinct from component identity, so one component can carry several obligations.
- `SynkrisisReconciler`: per-requirement SATISFIED/MISSING/UNAVAILABLE/INSUFFICIENT/UNVERIFIED; overall
  NO_TARGET/STARTING/OPERATIONAL/NOT_OPERATIONAL/INDETERMINATE. `SynkrisisAssessment` rejects OPERATIONAL without an
  effective target, a current authoritative snapshot and all requirements satisfied. Global hold is reported separately and
  does not rewrite readiness.
- Dynamic Themis-governed submission/activation and rollback-as-new-revision over HTTPS (`/oam/v1/target`,
  `/oam/v1/target/rollback`) with `Idempotency-Key` and `X-Expected-Revision`.
- Automatic reassessment on every reconciliation cycle and peer notice. Startup ingress: `PermissionAuthority` issues
  `INGRESS_ONLY` during STARTING only when the component's declared `admission` and `durability` obligations are both
  satisfied; NORMAL only when the full target is OPERATIONAL.

### CP-3 — Control, enforcement and recovery

- Interfaces: `Kybernetes-HTTP-OAM-API` and `Kybernetes-HTTP-CP-Mesh` (`KybernetesHttpApiServer`, JDK `HttpsServer`,
  bounded bodies and worker pool, safe error codes), `Kybernetes-RESTful-Metrics-API` (`/metrics`),
  `Kybernetes-JGroups-CP-Mesh` (Central mesh + `JGroupsAgentStateListener`; notice source bound to the configured Central's
  physical address). `Kybernetes-RESTful-Logging-API` is **not reimplemented**; it is the Echo-owned `Echo-Log-Access-API`.
- Themis: Kybernetes-owned operation contexts registered in the host `AuthorisationContextRegistry`
  (`KybernetesOperationCatalogue`, 13 operations) evaluated through the existing `LocalAuthoriser`; any absent, failed or
  non-permit decision denies. Agent routes also require a deployment-supplied Passport-to-instance binding. Agent-reported
  evidence quality is never trusted; a host `ComponentEvidenceQualifier` assigns it.
- Host enforcement (`HostProcessingGate`): default deny; exact-incarnation grants; heartbeat-bounded validity without
  renewal while isolated; known HOLD/SYSTEM_HALT/Themis revocation/integrity latch precedence; separate local readiness for
  ingress vs normal work; rejoin requires a fresh verified authority read; unverified responses (including invalid epochs)
  immediately remove current authority.
- Global control (`JdbcControlStateStore`): HOLD_GLOBAL only with an affirmative Themis decision; SYSTEM_HALT only with
  loss of both configured Centrals corroborated by at least two distinct Agents (`JdbcSystemHaltEvidenceStore`,
  database-time correlation window); clearing only after `ControlRecoveryVerifier` succeeds (`ControlStateRecoveryMonitor`
  performs automatic verified recovery). Agents latch local SYSTEM_HALT on dual Central loss, report it with a stable
  operation ID when a Central returns, and clear the latch only on a fresh, authoritative, Central-attested recovery proof.

## 3. Test cases executed (JDK 21)

| Test (display ID) | Kind | Result |
| --- | --- | --- |
| REGISTRY-0001, STATUS-0001, TARGET-0001.01, TARGET-0001.04, PERMISSION-0001 (`KybernetesContractTest`) | Unit | PASS |
| AUTH-0001 context catalogue; AUTH-0002/0003 Passport header codec | Unit | PASS |
| PERMISSION-0001/0002/0003, CONTROL-0001, AUTH-0001/0002, INGRESS-0001, RECOVERY-0001/0002, HALT-0001 (`HostProcessingGateTest`) | Unit (controlled clock, controlled authoriser) | PASS |
| REGISTRY-0002 Agent lifecycle; HALT-0001 dual-Central loss and verified local recovery | Component (controlled mesh client) | PASS |
| MESH-0001 protected JGroups notice → Agent poll (`JGroupsAgentStateListenerTest`) | Live two-channel JGroups, AES + AUTH, localhost | PASS |
| RECONCILE-0001/0002/0003, STATUS-0002 (`SynkrisisReconcilerTest`) | Unit | PASS |
| TARGET-0001.02/.03, PRIVACY-0001 XXE (`TargetXmlCodecTest`) | Unit | PASS |
| INGRESS-0001, PERMISSION-0001, CONTROL-0001 (`PermissionAuthorityTest`) | Unit | PASS |
| TARGET-0003.01/.02 (activation, idempotency, rollback-as-new-revision, immutability, stale expected revision, operation-ID reuse, 2-way concurrent activation, committed-but-response-lost, rolled-back-but-response-lost) | **Live PostgreSQL 16.5 (single node)**, controlled JDBC fault proxy | PASS |
| REGISTRY-0001 (identity-preserving re-registration, stale observation, deregistration idempotency, new incarnation, superseded operation) + cache refresh/invalidation | Live PostgreSQL 16.5 (single node) | PASS |
| CONTROL-0001 / RECOVERY-0001 (Themis-denied hold, uncorroborated halt, corroborated halt, unverified vs verified clear) | Live PostgreSQL; Themis decision and recovery verdict supplied as controlled inputs | PASS |
| HALT-0002 (one Agent report pending, second distinct Agent applies SYSTEM_HALT) | Live PostgreSQL | PASS |

Commands and observed outcomes:

- `mvn -B -pl kybernetes/kybernetes-api,kybernetes/kybernetes-agent,kybernetes/kybernetes-central -am verify` —
  BUILD SUCCESS. Kybernetes API 8, Agent 13, Central 10 unit tests; Central live ITs 4; upstream Calliope 433,
  Themis API 7, Core 88, Satellite 33, Central 61 + 7 ITs; 0 failures/errors/skips.
  [Log](../20261213T041534Z-bl-0013-kybernetes-focused-jdk21-verify.log)
- `mvn -B test` (solution-wide) — BUILD SUCCESS, 804 tests, 0 failures/errors/skips; 34 modules report "No tests to run".
  [Log](../20261213T041534Z-bl-0013-solution-wide-jdk21-test.log)
- An earlier JDK 25 attempt failed for toolchain reasons and was not used as evidence.

## 4. Acceptance-criteria traceability

| AC | Evidence status |
| --- | --- |
| AC-1 Boot and register | PARTIAL — registration/identity and default-deny host gate verified; two-Central + two-Agent multi-process boot **not executed** |
| AC-2 Registry integrity | PARTIAL — live single-node registry tests; full Central outage with fresh restart and concurrent observation **not executed** |
| AC-3 Heartbeat and status | PARTIAL — freshness, isolation expiry and local hold verified (unit/component); real partition **not executed** |
| AC-4 Authorised processing control | PARTIAL — actual host gate enforcement verified with controlled authoriser; live Themis/Keycloak denial, expiry, revocation **not executed** |
| AC-5 HA authoritative persistence | PARTIAL — both ambiguous commit branches and concurrency on single-node PostgreSQL; primary/standby failover and stale replica **not executed** |
| AC-6 Distributed state | PARTIAL — epoch-bound grants, isolation hold, JGroups notice delivery; live connected-Agent enforcement after activation across processes **not executed** |
| AC-7 Essential-service qualification | **UNRESOLVED** — only the `ControlRecoveryVerifier`/`ComponentEvidenceQualifier` boundaries exist; no Echo/Kybernetes functional-evidence assessor implemented or tested |
| AC-8 Global hold and system halt | PARTIAL — hold/halt persistence and quorum on live PostgreSQL; "protected database-independent halt" when the PostgreSQL pair is lost is **not implemented** (halt persistence needs the database; Agents hold locally on dual-Central loss) |
| AC-9 Verified restoration | PARTIAL — verified clear and host re-grant verified; partial/stale/conflicting recovery evidence against live services **not executed** |
| AC-10 Management and security | PARTIAL — Themis-gated routes, identity binding, bounded parsing; HTTPS route tests, Java-vs-HTTP equivalence and representative non-Java (Python) participant **not executed / not delivered** |
| AC-11 Diagnostics and independence | PARTIAL — no Mneme/Mnemosyne dependency (by construction); blocked synchronous Echo scenario **not executed** |
| AC-12 Evidence and scope | PARTIAL — exact candidate and logs retained; System test-plan cases **not executed** |
| AC-13 XML validation and dynamic activation | MOSTLY VERIFIED — schema/semantic validation, XXE rejection, atomic activation without restart (store level); HTTP/Themis end-to-end activation **not executed** |
| AC-14 Target, cache and readiness | PARTIAL — reconciliation, stale-evidence and cache expiry verified; cache partition across two live Centrals **not executed** |
| AC-15 Concurrent revisions and rollback | PARTIAL — concurrency, uncertainty and rollback on single node; across PostgreSQL failover **not executed** |

## 5. Implementation Guide conformance

- Defensive behaviour: every external input is bounded and schema-checked; uncertain database outcomes return UNRESOLVED,
  never success; Themis/transport/decoding failures deny; errors return fixed reason codes without echoing input,
  exception text or identities beyond the requested instance.
- Documentation: classes and significant methods carry Javadoc describing responsibility, authority and failure behaviour.
- Qualification: `KybernetesHttpApiServer` is 505 lines, exceeding the repository's 500-line convention.

## 6. Outstanding defects, qualifications and unexecuted verification

1. **No PostgreSQL HA failover test** (primary/standby promotion, old-primary fencing). `AuthoritativePostgres` only rejects
   in-recovery endpoints; fencing relies on the deployment's writer routing.
2. **No multi-process / two-Central integration** run; `KybernetesCentralEngine` has no end-to-end test and no `main`
   bootstrap or deployment descriptors.
3. **Essential-service supervision (AC-7) not implemented**; Echo and Kybernetes service assessment is only an injected
   verifier boundary.
4. **Database-independent SYSTEM_HALT** on PostgreSQL pair loss not implemented (see AC-8).
5. **Representative non-Java HTTP participant** (Python polling) not delivered; Java HTTP client is untested against a live server.
6. **HTTPS server routes have no automated tests**; Themis enforcement was exercised only through a controlled authoriser,
   not live Themis with Keycloak.
7. Agent-to-Passport binding, evidence qualification and recovery verification are deployment-supplied callbacks with no
   production implementation in this candidate.
8. Test Plan stable-ID coverage is partial; many Test Plan cases (BOOT, STATE, CACHE, HALT live, SERVICE, System) remain
   unexecuted.

## 7. Architectural conflicts / matters for adjudication

- **None blocking**, but the following need Solution Architect disposition:
  - Kybernetes registers its own Themis operation contexts (13) in the host registry without changing Themis vocabulary;
    policy grants for them do not yet exist.
  - SYSTEM_HALT corroboration rule (both Central IDs missing, reported by ≥2 distinct Agent identities within a heartbeat-
    lease window) is an implementation choice within the accepted halt contract.
  - The HTTP CP-Mesh carries the SignedPassport in an `X-Harmonia-Passport` header (opaque Base64URL envelope).

## 8. Scope confirmation

No automatic Pub/Sub/Praxis/Digital Twin derivation, Petasos routing, Ponos execution, Kleio audit, RETE diagnosis or Echo
logging duplication was implemented. No architecture artefact was modified. Nothing was staged, committed, pushed, merged,
rebased or tagged.
