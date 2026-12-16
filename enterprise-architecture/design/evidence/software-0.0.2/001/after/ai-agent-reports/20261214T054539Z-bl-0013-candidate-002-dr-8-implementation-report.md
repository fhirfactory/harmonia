<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Report — Candidate 002: DR-8 implementation (vocabulary, essential processing, cause-specific recovery)

**Report-Produced-At** · 2026-12-14T05:45:39Z (UTC, report emission; filename prefix derived from it).  
**Task** · [DR-8 implementation](../../before/ai-agent-tasks/unresolved-bl-0013-candidate-002-dr-8-implementation-task.md) (Task-Issued-At UNRESOLVED, DR-6).  
**Target** · `software-0.0.2/001`, BL-0013 Candidate 002. Architecture 1.1.42 unchanged.  
**Standing** · Engineering facts only. Not acceptance. Candidate 002 is **not** ready for independent review (see §6).  
**Git** · Branch `feature/BL-0013-kybernetes-control-plane-initial-implementation`, HEAD `a8a4436a83f05727d61859a57ed8a4223dc03f69`, nothing staged; no commit, push, merge, tag, reset, clean or stash.

## 1. DR-8.1 — Kybernetes authorisation vocabulary

| Condition | Evidence |
| --- | --- |
| Register the four types through the existing mechanism | `themis-foundation-vocabulary.json`: four `topics` (`kybernetesAgentParticipation`, `kybernetesGlobalControl`, `kybernetesOperationalTarget`, `kybernetesOperationalState`) with canonical `Domain=Health.Owner=Harmonia.Standard:software-0\.0\.2=Themis.Concept:000\.001=…`. There are 13 `infrastructureOperations` entries with the unchanged context ids. Following the Echo precedent, the release is raised to `software-0.0.2` and `AuthorisationDictionaryGenerator` now requires the new keys. The regenerated `AuthorisationDictionary` differs only in `SOFTWARE_RELEASE`, and `THEMIS-VOCAB-0003.01` passes. |
| Preserve identifiers, meanings, compatibility | No existing topic, operation, policy item, profile or Role changed. Themis api/core/satellite/central and Echo suites all pass (§5). |
| 13 contexts and semantics; ACCESS/CHANGE only | `KybernetesOperationCatalogue` now uses the governed canonicals. Context ids and functions are unchanged. |
| `SYSTEM_HALT_REPORT` inert, unauthorisable | It is registered as OperationalState + CHANGE, with its source note marking it inert. No reference policy grants it, which is asserted. |
| No new permissions, implicit grants or wildcards | The default policy repository grants no Kybernetes item. The reference policy stays wildcard-free (`kybernetes/README.md`). |
| Verify correspondence and effective decisions | New `GovernedKybernetesVocabulary` makes `HostLocalThemisSatellite` refuse to compose when any context differs in concept, function or IU flag, or when an extra or missing `kybernetes.*` context exists. `KybernetesPolicyCorrespondenceTest` adds a DR-8.1 test covering exact correspondence plus four divergence cases. Its existing tests decide all 13 contexts for four Roles with the real Themis validator and adjudicator, including denials and privilege separation. The live IT runs on the governed canonicals. |

## 2. DR-8.3 — cause-specific evidence (Themis interfaces investigated first)

**Existing Themis interfaces.**

- `ControlSignalSink.request(signal, reasonCode)` carries a bounded cause code. HOLD_GLOBAL codes are emitted by
  `CentralOperationalGate`, `PolicyRepositoryManagementService`, `PassportService` and `IdentityRoleAssignmentService`.
- `CentralManagementMessage.Readiness` / `JGroupsCentralManagementClient#readiness` returns
  `CentralManagementStatusReport.readinessFacts`. These facts are recomputed from Themis's verified repository probe.
- `MandatoryAuditCapture` exposes only `captureConfirmed(occurrence)`. There is no other relevant interface.

**Implementation.**

- **Attribution.** New table `kybernetes_control_cause` and record `ControlCause`.
  `JdbcControlStateStore.recordThemisCause` / `holdGlobal` record or re-assert the cause and advance the epoch in
  one serializable transaction. During SYSTEM_HALT the cause is recorded and the halt kept. A verified clear resolves
  exactly the causes at or before its epoch, atomically. `KybernetesThemisControlSink` now records the Themis reason
  code instead of an unattributed hold at a pre-read epoch.
- **Evidence.** `ThemisCauseCatalogue` classifies causes. `ThemisCauseResolutionVerifier` requires, for every
  active cause:
  - a fresh post-restriction heartbeat. This is necessary for every cause and never sufficient on its own.
  - for repository causes, Readiness facts requested after the cause assertion: at least one complete positive
    member report, and no false, missing or pair-loss fact from any member.
  - audit causes and unrecognised codes never clear automatically.

  `CompositeRecoveryVerifier` uses this. An unattributed HOLD_GLOBAL never clears automatically. Operator
  reassessment shares the verifier and cannot bypass it.
- **Concurrency.** A cause asserted after the verified snapshot rejects it (`CONTROL_CAUSE_NEWER_THAN_SNAPSHOT`).
  The clear is epoch-bound, so a concurrent re-assertion makes it `STALE_CONTROL_EPOCH`.
- **Fresh host permission.** Unchanged and tested earlier. A control-epoch change discards host grants, and work
  resumes only on a new grant.

**Precise missing contract (for Solution Architect consideration).** There is no existing Themis or Kleio interface
that supplies current, qualified evidence that mandatory authoritative audit capture is available again.
`MandatoryAuditCapture` can only attempt a capture. The readiness fact `mandatoryAuditCaptureAvailable` is a
construction-time "port installed" flag. Six Themis hold codes are affected: Passport, revocation, role-assignment,
role-assignment-result and repository audit, both unavailable and unconfirmed. Such holds therefore remain until a
contract exists, for example a Kleio capture-availability probe, or Themis readiness reporting a confirmed capture
after a given instant. No weaker substitute or competing audit check was implemented.

**Observation.** Themis SYSTEM_HALT requests remain refused at the sink under DR-3 (unchanged). As before, Themis
continues to withhold locally for those causes.

## 3. DR-8.2 — essential processing during restrictions

- `PermissionGrant.essentialDesignated` (new wire field; closed-shape decoding updated) marks participants whose
  component the active target declares with capability `essential` and which advertise it.
- `PermissionAuthority` issues only ESSENTIAL grants, and only to satisfied essential providers, under both
  HOLD_GLOBAL and a durable SYSTEM_HALT. Previously SYSTEM_HALT issued nothing.
- `HostProcessingGate` (halt bookkeeping extracted to `SystemHaltLatch`; 493 lines, within the Guide's 500-line limit):
  - during SYSTEM_HALT, ordinary and ingress work is always refused;
  - ESSENTIAL work needs either a current ESSENTIAL grant or a designation confirmed by an authenticated halt
    directive within `maximumGrantLifetime`;
  - Themis revocation, the integrity latch, readiness and the Themis decision take precedence;
  - an integrity failure or a new incarnation removes the designation.
- `DatabaseIndependentHaltCoordinator` re-publishes the active halt on every evaluation until verified recovery,
  including after pair loss eases. This removes a deadlock in which essential continuation, and with it Themis
  heartbeats, would lapse before recovery. `KybernetesAgent` treats a repeated directive as `confirmSystemHalt`.
- `EssentialProcessingPermission` supplies Themis Central's existing `ProcessingPermissionSource` through a method
  reference. The essential Themis operations it keeps available are enumerated in its Javadoc and the README: policy
  load and snapshot read, Passport issue/renew/Role change/revoke, Role eligibility, heartbeat and snapshot
  distribution, integrity verification and readiness.
- **Observations.**
  - `mayProcess()` has no operation argument, so the Themis Central essential class is granted as a whole. All
    operations behind that gate fall within the DR-8.2 categories.
  - Under pair loss, Themis Central's own repository prerequisite also fails. Themis-authorised OAM reads then
    depend on Satellite currency, and Themis denials take precedence.
  - Kybernetes internal halt control, probes, re-confirmation and recovery evaluation are PostgreSQL- and
    Themis-independent.

## 4. Files

- **Themis:** `themis-foundation-vocabulary.json`, `AuthorisationDictionary.java` (release constant),
  `AuthorisationDictionaryGenerator.java` (required keys).
- **kybernetes-api:** `KybernetesOperationCatalogue` (governed canonicals, `context()`), `PermissionGrant`.
- **kybernetes-host:** `GovernedKybernetesVocabulary` (new), `HostLocalThemisSatellite`,
  `KybernetesPolicyCorrespondenceTest`.
- **kybernetes-agent:** `HostProcessingGate`, `SystemHaltLatch` (new), `EssentialProcessingPermission` (new),
  `KybernetesAgent`, `KybernetesHttpStateClient`, `HostProcessingGateTest`.
- **kybernetes-central:**
  - New: `ControlCause`, `ControlCauseRows`, `ThemisCauseCatalogue`, `ThemisCentralReadinessProbe`,
    `ThemisCauseResolutionVerifier`.
  - Changed: `schema.sql`, `JdbcControlStateStore`, `CompositeRecoveryVerifier`, `KybernetesThemisControlSink`,
    `PermissionAuthority`, `DatabaseIndependentHaltCoordinator`, `KybernetesHttpSupport`.
  - Tests: `CompositeRecoveryVerifierTest`, `PermissionAuthorityTest`, `DatabaseIndependentHaltCoordinatorTest`,
    `HostLocalThemisAuthorisationLiveIT`.
- **Documentation:** `kybernetes/README.md`.

## 5. Verification (JDK 21; shell default is 25, so JAVA_HOME was pinned)

| Scope | Command | Result |
| --- | --- | --- |
| Focused reactor, 16 modules | `mvn -B -o -pl echo/echo-api,echo/echo-satellite,echo/echo-central,themis/themis-satellite,kybernetes/kybernetes-api,kybernetes/kybernetes-host,kybernetes/kybernetes-agent,kybernetes/kybernetes-central -am test` | **PASS** 862 tests, 0 failures/errors/skips ([log](../20261214T054539Z-bl-0013-candidate-002-dr-8-focused-jdk21-test.log)) |
| Live (Testcontainers PostgreSQL 16.5, Keycloak 26) | `mvn -B -o -pl kybernetes/kybernetes-agent,kybernetes/kybernetes-central install -Dit.test='HostLocalThemisAuthorisationLiveIT,TargetRevisionStoreLiveIT,PostgresHaFailoverLiveIT' -Dfailsafe.failIfNoSpecifiedTests=false` | **PASS** 16/16 ([log](../20261214T054539Z-bl-0013-candidate-002-dr-8-live-jdk21-verify.log)) |

The live `HostLocalThemisAuthorisationLiveIT` passes 6/6.

- A real revocation-audit failure produces an attributed hold. That hold survives live heartbeats, a restored test
  audit port, automatic checks and operator reassessment.
- A repository-integrity hold stays while readiness reports failure. A concurrent re-assertion makes the
  earlier-snapshot check, a direct stale clear and stale operator reassessment fail.
- The hold then clears automatically with its cause resolved.

Qualifications:

- Readiness facts and essential-service assessments came through their ports in the test, not from a running Themis
  Central management endpoint or Echo cluster.
- The repository cause was injected at the real sink with Themis's real reason code.
- A test-only SQL reset separates the two scenarios in the shared container.
- Themis Central's real `CentralOperationalGate` was not composed with `EssentialProcessingPermission` in a test,
  because of its bootstrap fixture cost. Unit tests cover the adapter.

## 6. Remaining before independent review (unchanged scope, NOT EXECUTED)

- CentralEngine and Agent launchers, and the reproducible multi-process deployment.
- Multi-process tests: two Centrals, several Agents, a PostgreSQL pair and Themis Central.
- The Python HTTP participant, which must also follow the new `essentialDesignated` grant field.
- Live Echo cluster and real Themis Central readiness binding (the deployment-identity path while withheld).
- Kleio audit port, metrics extension, Test Plan System cases, full regression, candidate patch and traceability
  table.
- Solution Architect consideration of the audit-capture resolution contract (§2).
