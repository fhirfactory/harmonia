Report-Produced-At: 2026-12-13T22:55:19Z

Source is the workspace UTC system clock sampled immediately before this Report was written.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0013 Candidate 002 · DR-7 host-local Themis Satellite integration (interim engineering Report)

**Task** · [DR-7 continuation Task](../../before/ai-agent-tasks/unresolved-bl-0013-candidate-002-dr-7-continuation-task.md)
(Task-Issued-At UNRESOLVED, DR-6). **Authority** · [Pending HCRL DR-7](../../../../../review/software-0.0.2/hcrl-software-0.0.2-001.pending.md#dr-7)
and its [eight issued conditions](../../before/ai-agent-tasks/20261213T222908Z-bl-0013-dr-7-disposition.md).
**State** · Branch `feature/BL-0013-kybernetes-control-plane-initial-implementation`, HEAD
`a8a4436a83f05727d61859a57ed8a4223dc03f69`, empty index, uncommitted working tree. Architecture 1.1.42 unchanged.
**Standing** · Interim. Candidate 002 is **not** ready for independent review; no acceptance is claimed.

## 1. Implementation

| Change | Purpose |
| --- | --- |
| New module `kybernetes/kybernetes-host` | Shared host composition for CentralEngine and Agent hosts (depends on `kybernetes-api`, `themis-core`, `themis-satellite`). |
| `HostLocalThemisSatellite` | Wires only existing Themis classes: `SatelliteAgent`, `SatelliteAuthorityState`, `SatelliteLocalAuthoriser`, `PolicyAdjudicator`, `PassportVerifier`, heartbeat and snapshot verifiers, `JGroupsSatelliteControlChannel` (production factory). Registers the 13 Kybernetes contexts at construction, before `start()`. Blocks authority on close. |
| `KybernetesHostRequestFacts` | Host-trusted request facts: VERIFIED only for host-stamped requests at the Kybernetes location within a freshness bound; INVALID otherwise. No adjudication. |
| `HostSatelliteSettings` | Deployment-provisioned Satellite identity and bounds; fail-closed validation; the identity credential is never rendered. |
| `ProvisionedAgentIdentityBinding` | Production implementation of the Passport-identity → component-instance binding that the CP-Mesh routes already require. No production implementation existed before; only tests supplied one. Deny-by-default. |
| `KybernetesOperationCatalogue` | **Privilege-separation correction.** Themis privileges match only on concept, function, time and location. Agent operations and global controls shared one concept + CHANGE function, so policy could not grant one without the other. The catalogue now uses separate Kybernetes-owned concepts for Agent participation, global control, target administration and read-only state. Context IDs, the 13-context inventory, the inert `SYSTEM_HALT_REPORT` and the Themis function vocabulary are unchanged. |
| `KybernetesThemisControlSink` | **Defect found by the live test.** After persisting `HOLD_GLOBAL`, notice construction could fail before local invalidation, and the error was reported as an unresolved hold. The sink now invalidates locally immediately after persistence, carries "no target" as an absent revision, and reports `THEMIS_HOLD_PERSISTED_NOTICE_UNDELIVERED` distinctly. |
| `kybernetes-central` POM | Depends on `kybernetes-host`. Test-scoped dependencies on the `themis-central` test-jar (Keycloak fixture) and `kybernetes-agent` (Agent-host PEP). |

`KybernetesCentralEngine` already took `AuthorisationContextRegistry` and `LocalAuthoriser` by injection and needed
no change; `HostLocalThemisSatellite` supplies both. The Themis Central dependency of `kybernetes-central` remains
limited to the `ControlSignalSink`/`ControlSignal` integration contract; no Themis Central authority is used.

## 2. DR-7 condition traceability

| Condition | Implementation / evidence | Status |
| --- | --- | --- |
| 1 Host-local Satellite for both host roles | `HostLocalThemisSatellite` serves CentralEngine and Agent hosts; the live test runs one per host role. | Implemented; live-verified (qualified, §3) |
| 2 Satellite remains PDP under signed policy, Passport, lifecycle, identity, revocation rules | Only Themis classes decide; unregistered/stale authority yields non-permit. | Live-verified |
| 3 Themis Central authoritative | Policy, issuance, revocation via real `PassportService` / ledger; Kybernetes holds no policy. | Live-verified |
| 4 Kybernetes enforces | `KybernetesThemisAuthorizer` (CentralEngine) and `HostProcessingGate` + `ThemisProcessingAuthorizer` (Agent). | Live-verified at PEP level; HTTP route level not re-run live |
| 5 No alternative PDP/subsystem | Host facts + IU facts are mandatory Themis host inputs, not decisions. | Met by construction |
| 6 Bootstrap/restricted recovery under Themis | Bootstrap identity cannot obtain a Kybernetes Role. Themis restricted-recovery itself not exercised. | Partial |
| 7 Identity binding, privilege separation, revocation, authorised recovery | Live test cases below. | Verified with qualification |
| 8 Shared host service | Registry accepts exact duplicate registrations; one instance can serve co-located components. Cross-process sharing has no existing Themis local IPC contract, so each Kybernetes process embeds its Satellite. | Implemented; noted |

## 3. Verification (JDK 21, `/usr/lib/jvm/java-21-openjdk-amd64`; shell default is JDK 25)

| Command / scope | Result |
| --- | --- |
| `mvn -B -o -pl echo/echo-api,echo/echo-satellite,echo/echo-central,themis/themis-satellite,kybernetes/kybernetes-api,kybernetes/kybernetes-host,kybernetes/kybernetes-agent,kybernetes/kybernetes-central -am test` | **PASS** 16/16 modules, 0 failures/errors/skips: Calliope 433; Themis API 7, Core 88, Satellite 33, Central 61; Echo API 12, Satellite 28, Central 112; Kybernetes API 10, Host 4, Agent 21, Central 37. [Log](../20261213T225511Z-bl-0013-candidate-002-dr7-focused-jdk21-test.log) |
| `mvn -B -o -pl kybernetes/kybernetes-central verify -Dit.test='HostLocalThemisAuthorisationLiveIT,TargetRevisionStoreLiveIT,PostgresHaFailoverLiveIT'` | **PASS** unit 37/37; live 15/15 (Themis host 5, target/registry 6, PostgreSQL HA 4). [Log](../20261213T225511Z-bl-0013-candidate-002-dr7-live-jdk21-verify.log) |

`HostLocalThemisAuthorisationLiveIT` (Keycloak 26 + PostgreSQL 16.5 containers):

1. Privilege separation and identity binding: an Agent Passport is permitted all 5 Agent operations and denied all 7 administrative ones; an operator Passport is the inverse. The HTTP Passport header round-trip is accepted. The binding rejects another instance and an unbound identity. **PASS**
2. Themis eligibility: an Agent identity cannot select the operator Role, the bootstrap identity cannot obtain a Kybernetes Role, and an invalid token is refused. **PASS**
3. Revocation on both host roles: after `PassportService.revoke`, the CentralEngine PEP denies, and the Agent-host gate stops NORMAL processing despite a valid Kybernetes grant. A reissued Passport restores both; the revoked Passport stays denied. **PASS**
4. Themis integrity failure: a refused revocation-completion audit makes Themis signal `HOLD_GLOBAL`. The hold is persisted in the Kybernetes PostgreSQL control state, local invalidation happens once, and one notice is published. An Agent cannot recover; an operator-authorised recovery clears to NONE. **PASS** (first run FAILED and exposed the sink defect in §1)
5. Registration and currency: a valid Keycloak token for a non-provisioned identity is refused Satellite registration and every decision is denied. Muting heartbeats blocks decisions; restored heartbeats resume them. **PASS**

**Qualification.** Signed heartbeats and snapshots reach the Satellites through an in-process implementation of the
Themis `SatelliteControlChannel` contract, backed by live Keycloak verification and the live ledger's revocation
currency. The JGroups Themis Central distribution leg and the two-node Themis Central were not re-executed with
Kybernetes; Themis's own accepted `ThemisCentralSatelliteLiveIT` covers that leg. The CentralEngine HTTP routes were
not run against the live Satellite in this pass.

## 4. Remaining gaps before independent review (unchanged obligations under DR-4)

- Runnable Kybernetes CentralEngine and Agent launchers, deployment configuration (TLS, JGroups, Satellite
  provisioning), and reproducible start/exercise/stop/cleanup. Existing `ThemisCentralApplication` and
  `LogCentralApplication` launchers identify the composition path; NOT IMPLEMENTED.
- Multi-process verification: two active CentralEngines, multiple Agents, partition and rejoin, halt delivery to
  real Agents, host enforcement evidence; NOT EXECUTED.
- Representative Python HTTP participant; NOT DELIVERED.
- Live Echo cluster essential-service evidence and Echo adapter runtime attachment; Kleio audit port; README;
  class-length review; candidate patch; full traceability table; Test Plan System cases including
  `THEMIS-RECOV-0004` and `LOGGING-SYSTEM-0002`; solution-wide regression; NOT EXECUTED or not yet produced.

## 5. Items for Solution Architect attention

- The catalogue concept split (§1) changes the Kybernetes-owned concept Topics that policies must reference. It is
  presented as an engineering correction required by the DR-5 privilege-separation condition, not as new Themis
  vocabulary. Review requested.
- Condition 8: no existing Themis contract supports one Satellite process serving several host processes, so each
  Kybernetes process embeds its own Satellite. No new IPC contract was invented.

## 6. Git and provenance

No stage, commit, push, merge, tag, reset, clean or stash. Candidate 001 artefacts, the independent review and
earlier Candidate 002 evidence are unchanged. `mvn install` refreshed local `~/.m2` SNAPSHOT artefacts only.
