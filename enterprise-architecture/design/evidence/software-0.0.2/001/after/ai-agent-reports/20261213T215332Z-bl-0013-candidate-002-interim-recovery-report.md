Report-Produced-At: 2026-12-13T21:53:32Z

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0013 Candidate 002 — Interim Engineering Report (post power-loss recovery)

**Tasks** · [Candidate 002 Task](../../before/ai-agent-tasks/unresolved-bl-0013-candidate-002-implementation-task.md) ·
[Recovery/continuation Task](../../before/ai-agent-tasks/unresolved-bl-0013-candidate-002-recovery-continuation-task.md)
(both Task-Issued-At UNRESOLVED, DR-6).  
**Authority** · [HCRL software-0.0.2/001](../../../../../review/software-0.0.2/hcrl-software-0.0.2-001.pending.md) DR-1–DR-6 (DR-7 pending);
[independent review](20261213T052729Z-bl-0013-candidate-001-independent-review.md); Architecture 1.1.42.  
**Standing** · **Interim. Candidate 002 is not yet a review candidate.** No candidate patch is emitted; no acceptance,
iteration advance or Git operation was performed.

## 1. Recovery findings

| Item | Finding |
| --- | --- |
| Branch / HEAD | `feature/BL-0013-kybernetes-control-plane-initial-implementation` / `a8a4436a83f05727d61859a57ed8a4223dc03f69` |
| Index | Empty (nothing staged) |
| Tracked modifications | `pom.xml` (Kybernetes module), Echo `EventDeliveryService`, `LogCentralRuntime`, `LogCentralAssembly` and their tests |
| Untracked | `kybernetes/`, `echo/echo-api/.../operational/`, software-0.0.2 review and evidence records |
| Corruption | None detected: no zero-length sources; full JDK 21 compile and test of all affected modules succeeded |
| Candidate 001 evidence | Patch checksum verified (`sha256sum -c` OK). `AgentHaltReportResponse`, `JdbcSystemHaltEvidenceStore`, `SystemHaltReportResult` are absent from the working tree and have no live references; they remain preserved as historical evidence inside the Candidate 001 patch. Nothing was deleted during recovery. |
| Surviving reports | Prior Failsafe summary (6/6 `TargetRevisionStoreLiveIT`) predated the Themis-sink live test; re-run below. |
| JVM | Default shell JVM is OpenJDK 25; all recorded runs pinned `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64`. |

## 2. Verification of pre-interruption work (source-checked)

- **Echo (DR-2 / AC-7).** `EchoOperationalObservation` carries only path + existing `DeliveryOutcome`; no LogEvent payload.
  Persistence maps only `COMMITTED` to functional; synchronous delivery only `ACCEPTED`; asynchronous admission `PENDING`/`ACCEPTED`.
  Viewer evidence is stored separately and excluded from required-service aggregation (`OPTIONAL_ADVISORY_SERVICE_IDS`),
  so it cannot produce `DOWN`. Service observations enter through `/mesh/v1/service-observation` under the existing
  `AGENT_OBSERVATION` context, Passport-to-instance binding and a row-locked, non-renewing registration-lease check.
  **Gap:** `KybernetesEchoOperationalObserver` is not yet attached to an executable Echo host composition (Echo
  modules intentionally do not depend on Kybernetes; attachment belongs to the host runtime, see §4).
- **PostgreSQL probes.** `PostgresMemberProbe` connects directly to one configured member, reads role/timeline, and on a
  primary performs a bounded (2 s query timeout) insert into `kybernetes_writer_probe` followed by rollback. No row is
  committed, so no alternative durable authority exists. `kybernetes_writer_probe` is created by the normal
  `schema.sql` initialisation (and defensively `IF NOT EXISTS` by the probe). Live-verified (§3).
- **Themis control (DR-5).** `KybernetesThemisControlSink` accepts only `HOLD_GLOBAL`, persists through
  `JdbcControlStateStore.holdGlobal`, and invalidates/notifies only after an `APPLIED` result; `SYSTEM_HALT` is rejected
  (`SYSTEM_HALT_REQUIRES_POSTGRESQL_PAIR_LOSS`). No vocabulary, context or privilege was added. Corrected this session:
  a failed local cache refresh after a durable hold now leaves the cache invalid (fail-closed) instead of throwing and
  suppressing peer notification.
- **Removed Central-loss functionality (DR-3).** No route, client method, store, table or quorum workflow remains.
  `SYSTEM_HALT_REPORT` remains an inert registered context; inventory is 13 (`KybernetesOperationCatalogueTest`).

## 3. Verification executed (JDK 21)

| Scope | Command | Result |
| --- | --- | --- |
| Focused reactor unit/component (Calliope, Themis API/Core/Satellite/Central, Echo API/Satellite/Central, Kybernetes API/Agent/Central) | `mvn -B -pl echo/echo-api,echo/echo-satellite,echo/echo-central,kybernetes/kybernetes-api,kybernetes/kybernetes-agent,kybernetes/kybernetes-central -am verify -Dit.test=TargetRevisionStoreLiveIT -Dfailsafe.failIfNoSpecifiedTests=false` | **PASS** — 433/7/88/33/61/12/28/112/10/21/37, 0 failures/errors/skips ([log](../20261213T215322Z-bl-0013-candidate-002-focused-jdk21-verify.log)) |
| Live PostgreSQL 16.5 single node (`TargetRevisionStoreLiveIT`): target revisions, registry, control hold/recovery, lease expiry, direct read/write probe with rollback, Themis `HOLD_GLOBAL` durable + `SYSTEM_HALT` rejected | `mvn -B -pl kybernetes/kybernetes-central -am verify -Dit.test='TargetRevisionStoreLiveIT,PostgresHaFailoverLiveIT' -Dfailsafe.failIfNoSpecifiedTests=false -Dsurefire.failIfNoSpecifiedTests=false` | **PASS** 6/6 ([log](../20261213T215322Z-bl-0013-candidate-002-kybernetes-central-liveit-jdk21.log)) |
| Live PostgreSQL 16.5 primary + streaming standby (`PostgresHaFailoverLiveIT`, new) | same command | **PASS** 4/4 — writer acceptance/refusal; `pg_promote` creates newer timeline and the former primary is refused (`WRITER_TIMELINE_FENCED`) at `AuthoritativePostgres`; stopping one member → `SURVIVOR_DEGRADED`, no halt; stopping both → one observer `INSUFFICIENT`, two observers `CONFIRMED`, `SYSTEM_HALT` directive produced with no database, recipients reported unconfirmed |

`-Dit.test` restricts Failsafe to Kybernetes classes because upstream Themis `*LiveIT` classes (Keycloak/Central
process plans) are outside this scope and previously exceeded bounded wait; they were not re-run and are not claimed.

**Not executed / blocked:** two-process active/active CentralEngine failover; multi-Agent multi-process host
enforcement; JGroups delivery of the halt directive to real Agents; Python HTTP participant; live Themis + Keycloak
authorisation/revocation for Kybernetes operations; live Echo cluster service evidence; Test Plan System cases;
`THEMIS-RECOV-0004`, `LOGGING-SYSTEM-0002`; solution-wide regression. The HA test is a single-host container pair
without an HA manager; it is not active/active Central assurance.

## 4. Architecture compliance — blocker requiring disposition

**Central authorisation composition (DR-5 item 1/3, DR-4 runtime).** Kybernetes HTTP routes require a
`LocalAuthoriser`. Evidence:

- Themis Central provides no `LocalAuthoriser`/application PEP. `CentralAssembly`/`CentralRuntime` expose repository,
  Passport and Role-assignment services; `CentralOperationPolicy` builds an adjudicator over the
  `InfrastructureOperationCatalogue` only, whose trusted-facts resolver returns `INVALID` for non-catalogue contexts,
  so Kybernetes contexts cannot be adjudicated there without changing Themis.
- The only implementation is `SatelliteLocalAuthoriser`. The accepted Themis element
  ([899d34ec…](../../../../../../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md))
  states components register contexts "with the local agent", every Satellite verifies Passport authority and
  adjudicates locally, and "the host enforces the decision at its operational boundary".
- Composing a PEP inside Kybernetes from Themis Core plus direct reads of the Themis repository would create a
  competing policy path and cross Themis' repository ownership.

The architecture therefore appears to require a host-local Themis Satellite (registered with a
deployment-provisioned Satellite identity) in each Kybernetes CentralEngine host. The assignment explicitly prohibits
reusing the Satellite authoriser "as a Central PEP merely to make the runtime executable". Whether a Kybernetes
CentralEngine host's local Themis Satellite is the intended conformant path is recorded for Solution Architect
disposition as HCRL DR-7. Executable `main` wiring, reproducible deployment, multi-process tests and the Python
participant are deferred until that disposition, since each needs real Themis decisions.

## 5. Acceptance gaps before independent review

AC-7 host attachment of Echo evidence; executable Central/Agent runtime and deployment (blocked by DR-7);
multi-process/partition/rejoin and host-enforcement evidence; Python participant; live Themis/Keycloak and Echo
integration; Echo logging in Kybernetes code paths; Kleio audit port; Kybernetes README; Test Plan System cases;
solution-wide regression; candidate patch and per-AC/Test-Plan traceability table.

## 6. Files changed this session

- `kybernetes/.../central/KybernetesCentralEngine.java` — fail-closed Themis-hold refresh handling.
- `kybernetes/.../central/repository/AuthoritativePostgres.java` — Javadoc corrected to describe the timeline fence.
- `kybernetes/.../central/halt/PostgresHaFailoverLiveIT.java` — new live replication/promotion/pair-loss IT.
- Evidence: this report, the recovery Task, two JDK 21 logs; HCRL DR-7 proposal.

Earlier Candidate 002 changes (Agent gate ordering/withdrawal/rebind, Synkrisis scope, operational status, service
assessment, pair-loss halt, writer fence, route decomposition, Echo observers) survived intact.

## 7. Git status

No commit, push, merge, tag, reset, clean, stash, staging or file discard was performed. Index remains empty.
