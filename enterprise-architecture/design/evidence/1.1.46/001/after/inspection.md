<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Architecture 1.1.46/001 · source inspection and impact

For [review](../../../../review/1.1.46/hcrl-1.1.46-001.pending.md) against
[1.1.45](../../../../register/1.1.45/hcrl-1.1.45-001.complete.md).
Source at e8563a76a6ca10dcd55f17a1534619ad98e5aaf9 plus the existing
unstaged BL-0015 working changes. Source links refer to that workspace.
These are static observations. They establish neither deployed values nor
accepted semantics. Recheck against the actual candidate before relying on them.

## Operation correspondence

* [themis-foundation-vocabulary.json](../../../../../../themis/themis-api/src/main/resources/net/fhirfactory/harmonia/themis/api/vocabulary/themis-foundation-vocabulary.json) contains ACCESS and CHANGE and no Kleio or
  FORWARD entry. [1.1.29 DR-6](../../../../register/1.1.29/hcrl-1.1.29-001.complete.md#dr-6)
  reserves correspondence. The [earlier investigation](../../../1.1.43/001/after/bl-0015-architecture-review.md#authority)
  likewise identifies a vocabulary gap. Generation alone supplies no provider.
* [InfrastructureOperationCatalogue.java](../../../../../../themis/themis-core/src/main/java/net/fhirfactory/harmonia/themis/core/vocabulary/InfrastructureOperationCatalogue.java) builds an IU-less request and rejects
  IU-required use of that builder. [RegisteredRequestContextFactsProvider.java](../../../../../../themis/themis-core/src/main/java/net/fhirfactory/harmonia/themis/core/context/RegisteredRequestContextFactsProvider.java)
  checks registered concept, function, IU presence, instant and location.
  [RequestValidator.java](../../../../../../themis/themis-core/src/main/java/net/fhirfactory/harmonia/themis/core/adjudication/RequestValidator.java) requires no IU requirements on an IU-less request
  and exact concept, reference and versioned requirement correspondence for an IU.
  [PolicyAdjudicator.java](../../../../../../themis/themis-core/src/main/java/net/fhirfactory/harmonia/themis/core/adjudication/PolicyAdjudicator.java) validates context before [CompleteItemAdjudicator.java](../../../../../../themis/themis-core/src/main/java/net/fhirfactory/harmonia/themis/core/adjudication/CompleteItemAdjudicator.java)
  matches concept and function and checks concern coverage. Distinct context
  strings alone cannot prove separate grants. Test identical actors, IU,
  recipient and bytes with only one purpose permitted, then invert the grant.
* [AuditAgent.java](../../../../../../kleio/kleio-core/src/main/java/net/fhirfactory/harmonia/kleio/core/AuditAgent.java) and [AuditOperation.java](../../../../../../kleio/kleio-core/src/main/java/net/fhirfactory/harmonia/kleio/core/AuditOperation.java) expose the need for trusted
  bindings. [JGroupsAuditExchange.java](../../../../../../kleio/kleio-core/src/main/java/net/fhirfactory/harmonia/kleio/core/transport/JGroupsAuditExchange.java) correlates submission and reply.
  [PostgreSqlAuditEventStore.java](../../../../../../kleio/kleio-persistence/src/main/java/net/fhirfactory/harmonia/kleio/persistence/PostgreSqlAuditEventStore.java) compares existing operation, assertion and
  detector on collision. Compare original subject operation separately from
  live/import authorisation purpose. Verify the result cannot expose stored
  content through an ordinary ACK. A separately callable status path has not
  been established by this inspection.
* [BootstrapAuthority.java](../../../../../../themis/themis-central/src/main/java/net/fhirfactory/harmonia/themis/central/bootstrap/BootstrapAuthority.java) can enter RECOVERY from OPERATIONAL while normal
  processing is withheld and essential processing permitted. [FileOccurrenceJournal.java](../../../../../../themis/themis-central/src/main/java/net/fhirfactory/harmonia/themis/central/journal/FileOccurrenceJournal.java)
  appends after verification and fails at capacity. [ThemisBootstrapRepositoryLoader.java](../../../../../../themis/themis-central/src/main/java/net/fhirfactory/harmonia/themis/central/bootstrap/ThemisBootstrapRepositoryLoader.java)
  records completion, reconciles a prior commit and requires confirmation before
  eligibility. This does not establish full production import. Reconcile
  journal provenance, actual labels and binding under [1.1.44](../../../../register/1.1.44/hcrl-1.1.44-001.complete.md).
* [ThemisCauseCatalogue.java](../../../../../../kybernetes/kybernetes-central/src/main/java/net/fhirfactory/harmonia/kybernetes/central/control/ThemisCauseCatalogue.java) distinguishes repository and audit capture
  causes. A specific cause, generic hold or heartbeat is insufficient proof
  of Themis adjudication loss. [1.1.42 DR-1–3](../../../../register/1.1.42/hcrl-1.1.42-001.complete.md#dr-1)
  retains operational and policy separation. Prove Kybernetes can lawfully
  originate and Kleio can verify a fresh assertion during the very outage
  being asserted. Otherwise the proposed exception remains unavailable.

## Timing constraints observed

| Source | Existing behaviour | Cross-owner check required |
| --- | --- | --- |
| Themis [CentralConfiguration.java](../../../../../../themis/themis-central/src/main/java/net/fhirfactory/harmonia/themis/central/launch/CentralConfiguration.java) and [JGroupsCentralManagementClient.java](../../../../../../themis/themis-central/src/main/java/net/fhirfactory/harmonia/themis/central/management/JGroupsCentralManagementClient.java) | Central interval range 100–300000 ms. Management waits reject sub-millisecond effective durations. | Match the selected cadence to Satellite maximum age, skew, Passport and revocation limits. A range is insufficient as an effective value. |
| [KybernetesCentralConfiguration.java](../../../../../../kybernetes/kybernetes-central/src/main/java/net/fhirfactory/harmonia/kybernetes/central/launch/KybernetesCentralConfiguration.java) and [CentralEngineSettings.java](../../../../../../kybernetes/kybernetes-central/src/main/java/net/fhirfactory/harmonia/kybernetes/central/CentralEngineSettings.java) | Separate heartbeat, observation, skew, authority, grant, startup, reconciliation and management parameters. Authority, grant and PostgreSQL probe lifetimes ≤ heartbeat lease. Observation lifetime ≤ four leases. Probe interval strictly less than half probe lifetime. | Preserve these software bounds during compatibility review. A still-current observation cannot extend an expired grant. Check precise integer division at the boundary. |
| [kybernetes_participant.py](../../../../../../kybernetes/participants/python/kybernetes_participant.py) | HTTP timeout defaults to 5 seconds with 0.1–120 accepted. Observation lifetime range 1–3600 seconds. | Compare negotiated limits, total body read, endpoint iteration and scheduling with Java expiry and grant ordering. A socket setting alone proves no total bound. |
| [PostgresMemberProbe.java](../../../../../../kybernetes/kybernetes-central/src/main/java/net/fhirfactory/harmonia/kybernetes/central/halt/PostgresMemberProbe.java) and [JdbcRegistrationLeaseReader.java](../../../../../../kybernetes/kybernetes-central/src/main/java/net/fhirfactory/harmonia/kybernetes/central/repository/JdbcRegistrationLeaseReader.java) | SQL query limits 2 and 3 seconds respectively. | Verify acquisition, driver rounding, both-member attempts and response fit the actual supervision cycle. |
| [AuditSatellite.java](../../../../../../kleio/kleio-core/src/main/java/net/fhirfactory/harmonia/kleio/core/AuditSatellite.java) and [JGroupsAuditExchange.java](../../../../../../kleio/kleio-core/src/main/java/net/fhirfactory/harmonia/kleio/core/transport/JGroupsAuditExchange.java) | Flush below deadline, deadline at most one day, grace no longer than deadline. Zero flush/grace allowed. Monotonic remaining wait and shared shutdown boundary. | Specify zero as immediate where intended. Prove sends, provider work and shutdown cannot strand workers. Confirm individually under partial batches. |
| [AuditHistory.java](../../../../../../kleio/kleio-persistence/src/main/java/net/fhirfactory/harmonia/kleio/persistence/AuditHistory.java) | One insertion sets a 5 second statement timeout. | Demonstrate total bound across connection, SQL, commit acknowledgement and release. This constant alone supplies no request guarantee. |
| [EventDeliveryService.java](../../../../../../echo/echo-satellite/src/main/java/net/fhirfactory/harmonia/echo/satellite/delivery/EventDeliveryService.java) | Distinct positive retry and shutdown durations. | Preserve [1.1.41 DR-3](../../../../register/1.1.41/hcrl-1.1.41-001.complete.md#dr-3). Retry exhaustion cannot declare permanent loss. Exercise ordinary blocking and bounded shutdown separately. |

No full deployment profile was supplied for numeric ratification. These examples
motivate the common rules. Each owner must enumerate remaining waits including
library settings and show the active value, unit and expiry outcome for every
applicable path before claiming compliance.

<a id="impact"></a>
## Baseline, backlog and verification impact

| Integrated baseline or dependency | Affected specification and required reconciliation |
| --- | --- |
| [Themis foundation 0.0.0](../../../../register/software-0.0.0/hcrl-software-0.0.0-001.complete.md) with qualifications | BL-0010/0011 000.003. [Themis Plan 000.002](../../../../../testing/plans/themis-test-plan.md) AUTHZ-0008, FACT-0004, FLOW-0001, SATL-0003, BOOT-0004, AUDIT-0003, CENT-0003/0005, RECOV-0004. Test registration, exact source, valid disconnected authority, invalidation, custody, import and cause-specific restoration. |
| [Logging 0.0.1](../../../../register/software-0.0.1/hcrl-software-0.0.1-001.complete.md) | BL-0012 000.006. [Logging Plan 000.007](../../../../../testing/plans/logging-test-plan.md) SYNC-0002, SHUTDOWN-0001, RESILIENCE-0001, STORE-0004, SYSTEM-0002. Preserve application acceptance, shutdown grace, durability uncertainty and privacy. No logging substitute for audit. |
| [Restricted 0.0.2 predecessor](../../../../register/software-0.0.2/hcrl-software-0.0.2-001.complete.md#dr-9) | BL-0013 000.004 and BL-0014 000.001. [Kybernetes Plan 000.004](../../../../../testing/plans/kybernetes-test-plan.v000.004.md) STATUS-0002, STATE-0002, PERMISSION-0001, MESH-0001, AUTH-0001/0002, BOOT-0002, RECOVERY-0001. Cross Java and Python, fresh evidence, stale grants, restricted recovery, control handoff and concurrent causes. |
| [Pending software-0.0.3](../../../../review/software-0.0.3/hcrl-software-0.0.3-001.pending.md) | [BL-0015 000.002](../../../../../backlog/BacklogItem-0015-Kleio-Initial-Implementation.v000.002.md) AC-1–2 and AC-6/14 retain original evidence. AC-3–5 and AC-7–11 need authority, timing, delivery, eligibility, import and control correspondence. AC-12–13 require integrated evidence. [Kleio Plan 000.002](../../../../../testing/plans/kleio-test-plan.md) CONFIG, MAND, AUTH, SAT, GROUP, STORE, REPLAY, READ, CONTEXT, THEMIS, JOURNAL, CAUSE, HOST, WITNESS and SOLUTION. Preserve all existing vectors until governed revision. |
| [Earlier Calliope work](../../../../register/software-0.1.0/hcrl-software-0.1.0-014.complete.md) | BL-0008 000.004 is an IU revision and digest dependency. No change to identity, digest, temporal semantics or prior acceptance. |
| Scheduled 0.0.4 System gate | [System Plan 000.002](../../../../../testing/plans/system-test-plan.md#integrated-paradeigma-gate) and [K01–K13](../../../software-0.0.2/001/after/kybernetes-outstanding-issues.md). Preserve earlier K01/K03 obligations and every before-reliance gate including K10. K13 applies per run. Repeat K12 at both submissions and K01–11, CP-1–3 and deployed Themis and Logging witnesses at the scheduled gate. |

No retroactive acceptance change. Carry the proposed timing inventory through
the next affected releases and future governed Pylai, Petasos, Ponos, Hestia,
Iris, Agora and other participant work. Include external time contracts,
UI responses, managed persistence, broker redelivery, workflow supervision
and deployment shutdown. Establish uncovered work through the backlog after
disposition. No new BL number, System gate waiver or schedule change is implied.
