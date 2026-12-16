<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Report — Candidate 002: information-type conditions and automatic Themis-integrity recovery

**Report-Produced-At** · 2026-12-14T05:03:14Z (UTC, report emission; filename prefix derived from it).  
**Task** · [Information-types and recovery direction](../../before/ai-agent-tasks/unresolved-bl-0013-candidate-002-information-types-and-recovery-direction-task.md) (Task-Issued-At UNRESOLVED, DR-6).  
**Target** · `software-0.0.2/001`, BL-0013 Candidate 002. Architecture 1.1.42 unchanged.  
**Standing** · Engineering facts only. Not acceptance. Candidate 002 is **not** ready for independent review (see §5).  
**Git** · Branch `feature/BL-0013-kybernetes-control-plane-initial-implementation`, HEAD `a8a4436a83f05727d61859a57ed8a4223dc03f69`, nothing staged; no commit, push, merge, tag, reset, clean or stash.

## 1. Information types: conditions applied

| Condition | Implementation evidence |
| --- | --- |
| Agent participation, global control, target administration and state reads independently authorisable | Four Kybernetes-owned concepts (`KybernetesAgentParticipation`, `KybernetesGlobalControl`, `KybernetesOperationalTarget`, `KybernetesOperationalState`) in `KybernetesOperationCatalogue`. `KybernetesPolicyCorrespondenceTest` decides all 13 contexts for four Roles with Themis's real `PolicyValidator`/`PolicyAdjudicator`: each Role is permitted exactly its class. |
| 13 contexts and semantics retained | Context ids, operations and functions unchanged. The test asserts the exact 13-entry concept/function table. |
| No new mechanism; no implicit extension | Only Themis's existing context registry, governed ACCESS/CHANGE functions and policy model are used. The inert `SYSTEM_HALT_REPORT` was returned to its original `OperationalState`+CHANGE binding. No Role can be authorised for it, so Agent participation cannot imply it. |
| Documented, with correspondence to the governed vocabulary and policy model | `kybernetes/README.md` § "Themis information types": concept table, 13-context correspondence, reference policy. |
| Policies authorise explicitly | The reference policy is wildcard-free: one concept per profile item, only the required functions. The test asserts no wildcard masks. The live IT policy was tightened to the same structure. |

**Observation for Solution Architect (no action taken).** The concepts are Kybernetes-owned Topics. They are not
entries in the release-governed `themis-foundation-vocabulary.json`, which incorporated `EchoOperationalEvent` under
software-0.0.1. Adding them there would change Themis's governed vocabulary and requires its own disposition.
Options: (a) keep correspondence as documented; (b) incorporate them into the Themis vocabulary source in a bounded
change following the Echo precedent.

## 2. Recovery clarification: automatic, evidence-verified restoration

- `ThemisIntegrityRestorationEvidence` (kybernetes-host) is new. It ties evidence to the restriction control epoch.
  If the host-local Satellite is OPERATIONAL at least one `disconnectedOperationBound` after the epoch was first
  observed, a trusted, integrity-checked Themis Central heartbeat was issued after the restriction. Themis signs
  heartbeats only while `CentralOperationalGate` is open and re-verifies the repository for each one.
- `CompositeRecoveryVerifier` (kybernetes-central) is new: it is the production `ControlRecoveryVerifier`. It requires
  fresh writer authority, no pair-loss halt, every required essential service current and AVAILABLE or DEGRADED,
  and Themis evidence. It reports the first unmet condition as a reason code.
- `ControlStateRecoveryMonitor` is the single clearance path. `check` clears automatically at the verified snapshot's
  epoch. `reassess` is operator-initiated, runs the same verifier, rejects a stale expected epoch and cannot bypass
  evidence.
- `/oam/v1/control/recover` now calls `reassess`. Previously it cleared at the caller-supplied epoch after
  verification.
- Agent: the `HostProcessingGate` integrity latch was never cleared in production, so recovery depended on a
  restart. It now clears automatically when a well-formed authoritative response reports `recoveryVerified`. A
  further fresh grant is required before work resumes.
- Qualification: Themis has no per-cause "resolved" signal. For a cause that does not close Themis's gate (for
  example revocation audit unavailable), the hold clears once Themis authority is evidenced current. Themis retains
  its own fail-closed handling and re-requests a hold on recurrence.

## 3. Verification (JDK 21, `/usr/lib/jvm/java-21-openjdk-amd64`; shell default is JDK 25)

| Scope | Command | Result |
| --- | --- | --- |
| Focused regression, 16 modules (Calliope, Themis, Echo, Kybernetes) | `mvn -B -o -pl echo/echo-api,echo/echo-satellite,echo/echo-central,themis/themis-satellite,kybernetes/kybernetes-api,kybernetes/kybernetes-host,kybernetes/kybernetes-agent,kybernetes/kybernetes-central -am test` | **PASS** 853 tests, 0 failures/errors/skips ([log](../20261214T050253Z-bl-0013-candidate-002-recovery-focused-jdk21-test.log)) |
| Kybernetes unit tests | (same run) | API 10, host 6 (new `KybernetesPolicyCorrespondenceTest` 2), Agent 22 (new integrity-latch recovery test), Central 41 (new `CompositeRecoveryVerifierTest` 4) |
| Live ITs | `mvn -B -o -pl kybernetes/kybernetes-agent,kybernetes/kybernetes-central install -Dit.test='HostLocalThemisAuthorisationLiveIT,TargetRevisionStoreLiveIT,PostgresHaFailoverLiveIT' -Dfailsafe.failIfNoSpecifiedTests=false` | **PASS** 15/15 ([log](../20261214T050253Z-bl-0013-candidate-002-recovery-live-jdk21-verify.log)) |

The `HostLocalThemisAuthorisationLiveIT` integrity case (Keycloak 26, PostgreSQL 16.5) now runs end to end:

1. Real `PassportService` audit failure, then a persisted `HOLD_GLOBAL`.
2. Themis heartbeats muted, so the Satellite blocks. The verifier reports `THEMIS_INTEGRITY_NOT_EVIDENCED` and
   operator `reassess` is REJECTED `RECOVERY_NOT_VERIFIED`.
3. Heartbeats restored. The automatic monitor clears to `NONE` at a higher epoch with no operator action.

Its essential-service evidence was a supplied AVAILABLE set, not a live Echo cluster.

## 4. Runtime findings (in scope, not yet implemented)

- Host Passports: Themis's existing `JGroupsCentralManagementClient` (`PassportAuthority.issue/renew`) is the
  production path, using deployment-provisioned identity evidence. No new contract is needed.
- Themis Central's `CentralOperationalGate` requires a `ProcessingPermissionSource` (ServiceLoader; default
  `() -> false`). In a Kybernetes-governed deployment it must reflect Themis Central's **essential** permission. If it
  followed normal permission, Themis would stop heartbeating under `HOLD_GLOBAL` and automatic recovery could never
  be evidenced. This is consistent with the accepted rule that essential control and recovery stay available during
  an ordinary hold. I'm recording it for review before implementing an adapter.

## 5. Remaining before independent review (unchanged gates, DR-4)

These are NOT EXECUTED or not implemented:

- CentralEngine and Agent launchers (standalone mains, properties, TLS, Passport client);
- reproducible multi-process deployment (two Centrals, multiple Agents, PostgreSQL pair, Themis Central over
  JGroups);
- the Python HTTP participant and Java/HTTP equivalence;
- host-side enforcement across processes;
- Echo cluster binding and live essential-service evidence;
- Kleio audit port;
- metrics extension;
- Test Plan System cases, including `THEMIS-RECOV-0004` and `LOGGING-SYSTEM-0002`;
- solution-wide regression on the final candidate;
- candidate patch and traceability matrix.

The failover IT is a two-container single-host setup and does not prove active/active Central behaviour.

## 6. Files changed in this activity

- `kybernetes-host`: `ThemisIntegrityRestorationEvidence` (new); `KybernetesPolicyCorrespondenceTest` (new).
- `kybernetes-central`: `CompositeRecoveryVerifier` (new); `ControlStateRecoveryMonitor` (reassess, epoch binding);
  `KybernetesControlOamRoutes` (recover → reassess); `KybernetesCentralEngine` (wiring); `CompositeRecoveryVerifierTest` (new);
  `HostLocalThemisAuthorisationLiveIT` (automatic recovery, explicit policy).
- `kybernetes-agent`: `HostProcessingGate` (`isIntegrityHeld`, Javadoc); `KybernetesAgent` (automatic latch clear); `KybernetesAgentTest`.
- `kybernetes-api`: `KybernetesOperationCatalogue` (inert context binding restored).
- `kybernetes/README.md` (new). Task, this Report and two logs under `software-0.0.2/001`.
