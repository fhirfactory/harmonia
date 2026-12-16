<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Kybernetes outstanding issues · software-0.0.2/001

All items are OPEN. This register supports [the preserved pending proposal](../../../../review/software-0.0.2/hcrl-software-0.0.2-001.pending.md#dr-9).
It consolidates the [independent findings](ai-agent-reports/20261215T222639.886998Z-bl-0013-candidate-002-distributed-independent-review.md#d-prioritised-findings-and-minimum-corrective-outcomes),
[implementation](ai-agent-reports/unresolved-bl-0013-candidate-003-implementation-report.md),
[continuation](ai-agent-reports/unresolved-bl-0013-candidate-003-completion-direction-report.md) and
[Test Report](ai-agent-reports/unresolved-bl-0013-candidate-003-test-report.md).
The last report's AC matrix, 25 case rows and 25 vector rows are incorporated as the detailed outstanding checklist.
Each case below includes **all** its vectors and remaining negative controls. No case is credited as complete.
Earlier confirmed defects remain open where corrections cover only part of the finding. No fresh distributed reproduction is implied.

A1–A7 refer to DR-1 through DR-7 of [Architecture 1.1.42](../../../../register/1.1.42/hcrl-1.1.42-001.complete.md).
DR numbers below are software decisions. AC numbers refer to [BL-0013 v000.004](../../../../../backlog/BacklogItem-0013-Kybernetes-Control-Plane-Initial-Implementation.v000.004.md).
Case names omit the common KYBERNETES- prefix from [Plan 000.003](../../../../../testing/plans/kybernetes-test-plan.v000.003.md).
Evidence below is historical and scoped by the release-preparation Report. Partial checks never remove the stated risk.

## Approved accountability and deadlines

[Solution Architect DR-9–11](../../../../register/software-0.0.2/hcrl-software-0.0.2-001.complete.md#dr-9)
accept the residual risks for isolated synthetic engineering. Follow
[BL-0014 revision 000.001](../../../../../backlog/BacklogItem-0014-Kybernetes-Corrections-and-Integrated-Assurance.v000.001.md) and the
[System schedule](../../../../../testing/plans/system-test-plan.md#integrated-paradeigma-gate).
Preserve every DR-9 restriction until expressly lifted.

Kybernetes engineering owns K01–K10 with the named collaborators. Correct and run focused negative tests before first dependent use, at latest before the 0.0.4 integrated campaign. K01 and K03 require earlier 0.0.3 work as specified. No later service is needed to correct core ordering, registration, writer, supervision or halt logic. Integration assurance must repeat **each row** on the exact 0.0.4 Paradeigma deployment under K12 before accepting that increment. Owners must retain source, fault and observed-effect evidence and seek explicit disposition of any remaining gap. Missing dependencies block the case. DR-10 approves these dates.

## Known implementation defects

| ID and trace | Current evidence and residual risk | Required result and witness |
| --- | --- | --- |
| K01 Critical · F1 · A2/3 · DR-8.3 · AC-4/9 · AUTH-0002, RECOVERY-0001 | Epoch bracketing rejects crossings. Fixture receipts lack original failure and operation binding. An unrelated capture or evidence expiring during probes can clear a live cause. | With Themis and Kleio in 0.0.3 bind affected function, scope, start decision and outcome through commit. Establish any shared failure domain. Reject unrelated, missing, false, thrown, delayed, conflicting or reasserted evidence even on operator recovery. Require every cause resolved. Verify capture and journal reconciliation separately from clearance. |
| K02 Critical · F2 · A2 · DR-3/8.2 · AC-6/8/9/11 · CONTROL-0001, HALT-0002, RECOVERY-0001 | Fresh confirmations, replay rejection and pending clear handling have local tests. Process-local epochs and pending state can lose restrictions or strand hosts after restart, competing hold or missed clear. | Reconcile halt identity and verified clearance across peers and epochs. Exercise late join, superseding activation, missed frames, failed publication, concurrent holds and both host and Central restarts. Observe cessation on expiry, sustained designated work only, and fresh admission separately at each host. |
| K04 Critical · F4 · A1 · DR-5/7/8 · AC-1/3/4/6 · STATUS-0001/0002, CONTROL-0001, PERMISSION-0001 | Java withdrawal time and Python ordering, lease and re-registration tests narrow replay risk. Incomplete incarnation, endpoint and decision consistency can admit stale work or suppress valid recovery. | Bind source, identity, readiness, scope, interval and ordering at use in both clients. Test conflicting fallback, stale positive after denial, later legitimate recovery, local revocation, integrity and halt before expiry. Enforce heartbeat cap without renewal and verify actual effects after rejoin. |
| K05 High · F5 · A1/5/6/7 · DR-4 · AC-1/5/6/13/14/15 · CACHE-0001, TARGET-0002/0003/0004, INGRESS-0001 | DIT shows STARTING ingress and matching snapshots. A grant racing activation or peer-local grace after restart can retain obsolete permission or reopen ingress. | Fence issuance against confirmed activation and rollback. Exercise delayed notices, cache split, cold peer restart, expiry and concurrent revisions. Prove coherent startup, immediate authority supersession and connected host enforcement. |
| K06 High · F6 · A1/5 · DR-4 · AC-1/2/3 · BOOT-0001, REGISTRY-0001/0002 | Lease tests and single-peer restart leave persisted presence liable to resurrection after complete outage. | Require fresh registration after all peers fail even within lease. Race duplicate identities, old updates and restart under restriction. Prove scoped current queries and no stale work. |
| K07 Critical · F7 · A2/6 · DR-3 · AC-5/8/9/15 · STATE-0001/0002, HALT-0002 | SQLState filtering, writer-use freshness and live promotion tests narrow earlier faults. Timeline memory resets on restart. Same-timeline checks alone cannot exclude a former writer under partition. Acquisition can outlast query bounds. False halt or divergent writes remain possible. | With PostgreSQL HA operations establish exclusive writer across promotion, split, stale replica and former-primary restart. Bound connection acquisition. Reject ambiguous evidence and distinguish credential/configuration failure, one vantage, surviving member and proven pair loss. Reconcile both lost-response branches before effects or retry. |
| K08 High · F8 · A2/5 · DR-2 · AC-3/7/14 · SERVICE-0001, RECONCILE-0001 | Conflict retention, pending distinction and Echo delivery/persistence success do not establish all functions. Peer traffic can mask failed control function and yield false OPERATIONAL. | With Echo independently impair sync ACK, async admission/delivery, committed persistence and actual control functions. Demonstrate survivor degradation, conflict/expiry, corroborated logical loss, optional viewer independence and fresh recovery. |

## Incomplete implementation

| ID and trace | Current evidence and residual risk | Required result and witness |
| --- | --- | --- |
| K03 Critical · F3 · A1/3 · DR-7/8.1/8.2 · AC-4/8/11 · BOOT-0002, AUTH-0001 | Separate suppliers and endpoint checks exist. Test wiring and readiness assertions cannot establish production Themis host permission. Recovery may stop or routine work may inherit excessive authority. | Themis and Kybernetes must bind each operation to current designation, host permission and host-local Satellite authority before restricted Kleio use in 0.0.3. Test denied routine management, expiry, revocation, shutdown and essential bootstrap/recovery without PostgreSQL, Mneme or synchronous Echo. Preserve approved vocabulary. |
| K09 High · F9 · A4 · DR-4/5/7 · AC-1/4/6/10 · MESH-0001, AUTH-0001/0002 | JGroups notices and HTTP lifecycle work in the DIT. Missing native operations and recipient outcome reporting can conceal divergent enforcement. | Complete Java and HTTP lifecycle, permission and enforcement reporting. Compare authenticated scopes, denials, retries, disconnect and actual effects on Java and non-Java hosts. |

## Incomplete integration

| ID and trace | Current evidence and residual risk | Required result and witness |
| --- | --- | --- |
| K10 Critical · F9 · A3/4 · DR-3/7/8 · AC-4/8/9 · HALT-0001, RECOVERY-0001 | In-process sink and local denial exist. Standalone delivery and failed one-shot handoff recovery are missing. Integrity failure may never reach global hold. | With Themis establish attributable cross-process delivery and reconciliation of uncertain outcomes. Force dropped and repeated signals, observe durable hold and host denial, distinguish instance failure and reachability. Never infer pair loss from a signal. |
| K11 High · F10 · A4 · DR-5/7 · AC-10/11 · PRIVACY-0001, AUTH-0002, BOOT-0002 | Bounded HTTP reads, safe codes and freshness metrics cover only some paths. Incomplete Echo integration, startup DDL and unproven least privilege risk lost diagnostics, disclosure and excess database authority. | Kybernetes, Echo and deployment owners before 0.0.4 campaign must complete Local-Logger and governed retrieval, demonstrate independent diagnostics under failure, deny PHI and wrong scopes, verify observational metrics, schema partial-start recovery, permission/persistence separation and least-privilege identities. |

## Outstanding verification

| ID and trace | Current evidence and residual risk | Required result and witness |
| --- | --- | --- |
| K12 High · F11 · A1–7 · DR-1/4/7/8 · AC-1–15 · CP-1–3 | Partial case evidence, earlier FAIL and TIMEOUT, no complete regression/integration on final-6. Cross-service failure may escape detection. | Integration assurance must run exact-source component, full regression, integration, architecture and Guide conformance at the next 0.0.3 submission and repeat at 0.0.4. At 0.0.4 execute all K01–K11 witnesses and plan cases including TARGET-0001 schema, semantic and independently declared omission negatives, OAM denial, immutable rollback, required Ergon loss with queued work, actual ingress durability and downstream ACK. Include THEMIS-RECOV-0004 and LOGGING-SYSTEM-0002. Later runs qualify their own source only. |

## Documentation and evidence deficiencies

| ID and trace | Current evidence and residual risk | Required result and witness |
| --- | --- | --- |
| K13 High · F11 · AX-08/17 · DR-1/4/6 · AC-12 · Plan §System verification and submission | Complete current replay is available. Historical inventories omit 32 paths in final-5/6, event times and some execution bindings remain unresolved. Earlier reports overstate completeness. False attribution could support an invalid acceptance. | DR-9 and DR-11 accept these gaps, outstanding independent assurance and missing checks for 0.0.2 only. Release engineering must bind every future run to a complete source and configuration inventory starting at 0.0.3. Recheck educational Javadoc, decomposition, package ownership and failure documentation with each correction. No retrospective timestamps. |
