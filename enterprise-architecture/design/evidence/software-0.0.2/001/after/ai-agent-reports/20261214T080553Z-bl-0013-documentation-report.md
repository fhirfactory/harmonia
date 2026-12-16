Report-Produced-At: 2026-12-14T08:05:53Z

Report timestamp source: `date -u` was invoked immediately before report emission. The Task-Issued-At event remains unresolved in the corresponding Task record; no historical timestamp was inferred.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0013 — Kybernetes documentation implementation report

**Target** · `software-0.0.2/001`  
**Task** · [unresolved-bl-0013-documentation-hold-task.md](../../before/ai-agent-tasks/unresolved-bl-0013-documentation-hold-task.md)  
**Disposition** · Documentation assignment completed. Candidate 002 remains pending and unaccepted. No HCRL, DR, release, or Git transition was performed.

## Result

- Reviewed all **110 production Java source files** in the four Kybernetes modules. Added or materially expanded documentation in **105**; the other five had adequate existing documentation. Every explicit public/protected type and operation is documented; non-obvious state transitions, trust boundaries, concurrency, retries and failure handling are explained in the affected classes.
- Expanded `kybernetes/README.md` with actual module/runtime composition, required injection/configuration, HTTP and JGroups contracts, PostgreSQL schema/authority, security and ownership boundaries, recovery behavior, tests, and implementation gaps. It explicitly distinguishes documented behavior from absent or unverified behavior and is not presented as architectural authority.
- Created the formal Task record with unresolved issuance time and the Report record at its attributable UTC production time.
- No production logic, API, dependencies, tests, XSD, schema, pending HCRL or prior evidence were changed. No files were staged, committed, tagged, merged or pushed. Candidate 002 development was not resumed.

## Production Java source files reviewed

Each filename is relative to the exact directory shown; together these entries enumerate all 110 reviewed production Java sources.

### `kybernetes-api`

- `kybernetes/kybernetes-api/src/main/java/net/fhirfactory/harmonia/kybernetes/api/domain/`: `Availability.java`, `ComponentIdentity.java`, `ComponentObservation.java`, `ComponentRequirement.java`, `ControlDirective.java`, `ControlState.java`, `CurrentStateSnapshot.java`, `EvidenceQuality.java`, `OperationalStatus.java`, `OperationalTargetState.java`, `PermissionGrant.java`, `PermissionScope.java`, `RequirementAssessment.java`, `RequirementOutcome.java`, `ServiceAssessment.java`, `ServiceCondition.java`, `ServiceEvidenceType.java`, `ServiceMemberObservation.java`, `StateChangeNotice.java`, `SynkrisisAssessment.java`, `SystemReadiness.java`.
- `kybernetes/kybernetes-api/src/main/java/net/fhirfactory/harmonia/kybernetes/api/security/`: `KybernetesOperationCatalogue.java`, `KybernetesOperation.java`, `KybernetesThemisAuthorizer.java`, `SignedPassportHeaderCodec.java`.

### `kybernetes-host`

- `kybernetes/kybernetes-host/src/main/java/net/fhirfactory/harmonia/kybernetes/host/themis/`: `GovernedKybernetesVocabulary.java`, `HostLocalThemisSatellite.java`, `HostSatelliteSettings.java`, `KybernetesHostRequestFacts.java`, `ProvisionedAgentIdentityBinding.java`, `ThemisIntegrityRestorationEvidence.java`.

### `kybernetes-agent`

- `kybernetes/kybernetes-agent/src/main/java/net/fhirfactory/harmonia/kybernetes/agent/`: `AgentHealthProvider.java`, `AgentStateChangeChannel.java`, `KybernetesAgent.java`.
- `kybernetes/kybernetes-agent/src/main/java/net/fhirfactory/harmonia/kybernetes/agent/control/`: `EssentialProcessingPermission.java`, `HostProcessingGate.java`, `LocalProcessingReadiness.java`, `ProcessingAuthorizer.java`, `ProcessingDecision.java`, `ProcessingWorkClass.java`, `SystemHaltLatch.java`, `ThemisProcessingAuthorizer.java`.
- `kybernetes/kybernetes-agent/src/main/java/net/fhirfactory/harmonia/kybernetes/agent/mesh/`: `AgentControlClient.java`, `AgentRegistrationResponse.java`, `AgentStatePollResult.java`, `AgentUpdateResponse.java`, `JGroupsAgentStateListener.java`, `KybernetesEchoOperationalObserver.java`, `KybernetesHttpStateClient.java`.

### `kybernetes-central`

- `kybernetes/kybernetes-central/src/main/java/net/fhirfactory/harmonia/kybernetes/central/`: `CentralEngineSettings.java`, `KybernetesCentralEngine.java`.
- `kybernetes/kybernetes-central/src/main/java/net/fhirfactory/harmonia/kybernetes/central/control/`: `CompositeRecoveryVerifier.java`, `ControlRecoveryVerifier.java`, `ControlStateRecoveryMonitor.java`, `KybernetesThemisControlSink.java`, `PermissionAuthority.java`, `ThemisCauseCatalogue.java`, `ThemisCauseResolutionVerifier.java`, `ThemisCentralReadinessProbe.java`.
- `kybernetes/kybernetes-central/src/main/java/net/fhirfactory/harmonia/kybernetes/central/halt/`: `ControlDirectivePublisher.java`, `DatabaseIndependentHaltCoordinator.java`, `DatabaseMemberEvidence.java`, `DatabaseMemberRole.java`, `HaltPropagationState.java`, `MappedPostgresMemberIdentityResolver.java`, `PairLossAssessment.java`, `PairLossCondition.java`, `PairLossQualifier.java`, `PostgresMemberIdentityResolver.java`, `PostgresMemberProbe.java`, `PostgresProbeBatch.java`, `PostgresProbeEvidenceRegistry.java`, `PostgresTimelineFence.java`, `RecoveryEvidence.java`, `WriterFenceDecision.java`.
- `kybernetes/kybernetes-central/src/main/java/net/fhirfactory/harmonia/kybernetes/central/http/`: `ComponentEvidenceQualifier.java`, `KybernetesAgentMeshRoutes.java`, `KybernetesControlOamRoutes.java`, `KybernetesHttpApiServer.java`, `KybernetesHttpSupport.java`, `KybernetesMetricsRoutes.java`, `KybernetesServiceEvidenceRoutes.java`.
- `kybernetes/kybernetes-central/src/main/java/net/fhirfactory/harmonia/kybernetes/central/mesh/`: `JGroupsCentralMesh.java`.
- `kybernetes/kybernetes-central/src/main/java/net/fhirfactory/harmonia/kybernetes/central/repository/`: `AuthoritativePostgres.java`, `ControlCause.java`, `ControlCauseRows.java`, `ControlStateResult.java`, `JdbcControlStateStore.java`, `JdbcCurrentStateQueries.java`, `JdbcCurrentStateStore.java`, `JdbcRegistrationLeaseReader.java`, `JdbcTargetOperationQueries.java`, `JdbcTargetRevisionStore.java`, `JdbcTargetSchemaInstaller.java`, `RegistrationResult.java`, `StateUpdateResult.java`, `TargetActivationResult.java`, `TargetAuthoritySnapshot.java`, `TargetRevision.java`.
- `kybernetes/kybernetes-central/src/main/java/net/fhirfactory/harmonia/kybernetes/central/service/`: `EssentialServiceAssessor.java`, `EssentialServiceEvidenceRegistry.java`, `EssentialServiceEvidenceSource.java`, `ServiceMemberEvidence.java`.
- `kybernetes/kybernetes-central/src/main/java/net/fhirfactory/harmonia/kybernetes/central/state/`: `ControlPlaneSnapshotReader.java`, `ControlPlaneStateSnapshot.java`, `StateCache.java`, `StateCacheSnapshot.java`.
- `kybernetes/kybernetes-central/src/main/java/net/fhirfactory/harmonia/kybernetes/central/synkrisis/`: `SynkrisisReconciler.java`, `TargetDocumentValidationException.java`, `TargetXmlCodec.java`.

## Documentation files updated

- `kybernetes/README.md` — expanded and corrected; implementation behavior, ownership, interface, persistence and recovery gaps are explicit.
- The 105 production source files identified above whose Javadoc changed. All 110 sources in the inventory were reviewed.
- `enterprise-architecture/design/evidence/software-0.0.2/001/before/ai-agent-tasks/unresolved-bl-0013-documentation-hold-task.md` — formal Task, preserving unresolved issuance time and the verbatim user-issued task.
- `enterprise-architecture/design/evidence/software-0.0.2/001/after/ai-agent-reports/20261214T080553Z-bl-0013-documentation-report.md` — this Report.

No other Markdown document, test source, schema, XSD, POM, candidate, HCRL or DR was changed.

## Documentation coverage

- **API/domain:** record component meanings, enum semantics, validation bounds, immutability, freshness windows, target dependency constraints, versioned closed wire decoding and the distinction among Current-State, Operational-Target-State, readiness, overall status, control and grants.
- **API/security and host/Themis:** operation-to-context registration, PEP delegation, Passport transport versus verification, host request facts, exact deployment identity binding, Satellite lifecycle and cause-bound integrity-restoration evidence. Themis owns policy and authorisation; the host adapter neither creates grants nor duplicates policy.
- **Agent:** registration/lease/re-registration lifecycle, scheduling and poll sequence fencing, local gate precedence, grant expiry, transport loss, Themis revocation, integrity latch, HALT confirmation/clear rules, HTTPS response outcomes, JGroups notice semantics and bounded Echo observation coalescing.
- **Central reconciliation and status:** coherent PostgreSQL source reads, Synkrisis requirement matching, target readiness, service evidence qualification, `OperationalStatus`, global controls and permission scope derivation.
- **Target and persistence:** secure bounded XML/XSD parsing, immutable target revisions, digest checks, idempotency reservations, rollback as a new revision, transaction uncertainty, schema initialization, registration history, leases and state/control epoch semantics.
- **HA, recovery and operations:** direct PostgreSQL member probes, corroboration and timeline fencing; `HOLD_GLOBAL`/`SYSTEM_HALT`; cause-specific recovery; HTTP/JGroups contracts; metrics freshness semantics; test boundaries and unimplemented launch/runtime integrations.
- **Ownership:** Kybernetes owns operational status, supervision, restrictions and recovery; Themis owns security and authorisation; Kleio owns AuditEvent capture and durable audit records; Echo owns Logging. The README documents the boundaries and the absence of a direct Kybernetes Kleio persistence/API integration.

The requested `HOLD_LOCAL` case is documented explicitly as absent: there is no named `ControlState`, wire directive or Central operation for it. Local readiness, rejoin fencing, transport loss, Themis revocation, integrity failure and the per-host system-halt latch are local gate conditions, not a distributed `HOLD_LOCAL` transition.

## Discrepancies and implementation findings for Solution Architect review

These are documentation findings only. No corrective implementation or HCRL amendment was made.

1. **Pair-loss HALT recovery is not wired.** `KybernetesCentralEngine` calls `DatabaseIndependentHaltCoordinator.evaluatePairLoss`, but production code does not call `clearAfterVerifiedRecovery`. The clear implementation is present and testable, but the transient coordinator can remain halted after pair restoration. This does not meet a reading that assumes automatic pair-loss restoration.
2. **Audit-capture cause resolution is absent.** `ThemisCauseResolutionVerifier` keeps mandatory audit-capture causes unresolved because neither the Themis/Kleio interaction in this source set nor the current interfaces provide qualifying evidence that durable AuditEvent capture recovered. Restored Themis heartbeats alone do not clear them. Unrecognised and unattributed causes also fail closed.
3. **Async Echo evidence is admission, not delivery.** `KybernetesEchoOperationalObserver.functional` treats `PENDING` as functional for `ASYNCHRONOUS_ADMISSION`; the current type/producer does not prove subsequent Central delivery. Viewer evidence remains advisory.
4. **No Kybernetes heartbeat producer.** `KYBERNETES_MEMBER_HEARTBEAT` exists in the evidence vocabulary, but no production class in the reviewed source set produces that member evidence.
5. **Misleading service metric name.** `kybernetes_service_evidence_current` is populated from `ServiceAssessment.authoritative`, not a current-time freshness test. The README now states that consumers cannot treat the metric as proof of freshness.
6. **Target read omits source XML.** `GET /oam/v1/target` returns the state projection with revision/target identity and requirement outcomes; it does not expose the accepted XML or full declared target. The target-read operation therefore does not retrieve the retained source representation.
7. **Schema authority conflict.** Central startup invokes `JdbcTargetRevisionStore.initializeSchema`; the installer executes separate auto-commit DDL statements, so the runtime identity needs DDL privileges and a partial install can remain after failure. This conflicts with older store guidance recommending database-owner pre-provisioning. The README records the current behavior without choosing a replacement model.
8. **Unused Central peer-liveness settings.** `KybernetesAgent` validates `centralEngineIds` and `centralHeartbeatTimeout` but does not use them to evaluate Central peer liveness. This remains a configuration/API purpose discrepancy.
9. **Misleading LiveIT display name.** `HostLocalThemisAuthorisationLiveIT` line 332 is named “DR-7 Themis integrity failure holds Kybernetes; restored Themis evidence clears it automatically”. Its test at lines 396–410 explicitly restores heartbeats and verifies that the mandatory audit-capture cause does not clear automatically or through operator reassessment. The test was left unchanged under the Report-only disposition.
10. **No distributed `HOLD_LOCAL`.** The task requests documentation of the behavior, but the implementation has no named enum, wire directive or Central endpoint; only local gate conditions exist.
11. **No complete deployment/participant surface.** There is no Central/Agent launcher, runtime configuration binder, reproducible multi-process deployment, representative Python HTTP participant, enforcement-outcome reporting endpoint or Kybernetes Logging API route. The README describes only interfaces that exist and does not invent deployment steps.
12. **Authority-standing note.** BL-0013 revision `000.004` is marked “Candidate for Solution Architect review”, while the pending software HCRL cites it as the work specification. The Task and Report preserve both facts; directory placement or citation is not treated as acceptance.

## Files exceeding 500 lines

The Solution Architect disposition recorded in the Task authorized documenting in place and deferring decomposition. Current source lengths after documentation are:

- `HostProcessingGate.java` — 607 lines.
- `KybernetesHttpStateClient.java` — 574 lines.
- `JdbcCurrentStateStore.java` — 559 lines.
- `JdbcTargetRevisionStore.java` — 528 lines.

No decomposition or implementation refactoring was performed.

## Verification

- **Java 21 compilation equivalence:** baseline and modified production sources were compiled with `javac --release 21 -g:none -proc:none` and the same Maven classpath. All **154 `.class` files** were byte-identical (154 baseline, 154 current).
- **Java token equivalence:** comment-stripped, whitespace-normalized source comparison covered all **136 Java files** in the baseline manifest (110 production and 26 test); **0 token differences**, 0 missing files.
- **Other baseline files:** all seven non-Java baseline files other than `kybernetes/README.md` are byte-identical; README is the expected documentation change. New Task/Report records are outside the starting manifest.
- **Javadoc/doclint:** Java 21 `javadoc --release 21 -Xdoclint:all -quiet` over the 110 production sources exited **0**, with **0 errors**. It emitted two warnings for compiler-generated default constructors in `EssentialServiceAssessor` and `PairLossQualifier`; adding explicit declarations solely to attach constructor comments would exceed the documentation-only scope.
- **Reactor tests:** `JAVA_HOME` set to Java 21; command `mvn test -pl kybernetes/kybernetes-api,kybernetes/kybernetes-host,kybernetes/kybernetes-agent,kybernetes/kybernetes-central -am` exited **0**. The selected reactor completed **1,444 tests**, including **88 Kybernetes tests**, with no failures, errors or skips.
- **Not run:** Central Failsafe `*LiveIT` tests (`verify`) were not run; they require Testcontainers/Docker, PostgreSQL HA and live Keycloak infrastructure. The repository-wide `mvn test`, solution-wide regression/System tests, multi-process deployment and external participant checks were not run. They are reported as unexecuted, not as passes.

Baseline context: the starting manifest covered 144 Kybernetes paths and was captured at `2026-12-14T07:29:17Z`. The execution plan records a pre-change 156-path fingerprint of `82380e17…`, differing from an earlier Codex fingerprint `e9ccedf7…`; those historical fingerprints are preserved as context, not reconciled by guessing. Final bytecode, token and non-Java checks above establish the documentation-only result against the retained baseline.

## Remaining limitations and closure

- No explicit production source Javadoc remains missing for a declared type or explicit public/protected method under the performed audit. The two doclint warnings are limited to implicit default constructors noted above.
- The absent launcher, runtime configuration, Kleio evidence contract, pair-loss clear call, target XML read surface and other findings remain implementation limitations. This Report documents them but does not resolve them.
- Candidate 002 remains pending and unaccepted. No implementation continuation, release allocation, HCRL advancement/completion, commit or push is authorized by this Report. Further development requires explicit Solution Architect authorization.