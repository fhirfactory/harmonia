Report-Produced-At: UNRESOLVED

Known time context: 2026-12-15 12:32 local was supplied with the assignment; timezone/offset and seconds were unavailable. This is not an attributable completed-report timestamp.

Event source: The system timestamp for completed report emission was not exposed in attributable form. Preserve the unresolved event and filename prefix for Solution Architect treatment; do not infer a replacement time.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0013 Candidate 002 distributed runtime — Test Report

**Task** · [Continuation Task](../../before/ai-agent-tasks/unresolved-bl-0013-candidate-002-distributed-runtime-continuation-task.md)  
**Candidate** · `software-0.0.2/001`, Candidate 002; pending and unaccepted.  
**Architecture / Backlog / Test Plan** · `1.1.42` / BL-0013 `000.004` / Kybernetes Test Plan `000.003`.  
**Review** · [Pending HCRL](../../../../../../design/review/software-0.0.2/hcrl-software-0.0.2-001.pending.md).  
**System Plan** · [Harmonia System Test Plan](../../../../../../testing/plans/system-test-plan.md).

## Environment and scope

- Linux, OpenJDK `21.0.13.1`, Docker `29.1.3`, Testcontainers `2.0.5`.
- The process LiveIT used real PostgreSQL primary/standby containers with synchronous replication, two live Keycloak/Themis Central JVMs, two Kybernetes Central JVMs, two independent Agent hosts, one Python HTTP participant, and one embedded Log-Central runtime within the Echo-enabled Agent host.
- Test credentials, certificates, OIDC evidence, JGroups keys and configuration were generated under the JUnit temporary directory with owner-only permissions. The event payloads were synthetic and contained no patient data.
- The Evidence below is a bounded test report. Failsafe XML/text files under `target/` are build outputs and are not represented as durable HCRL evidence.

## Executed verification

| Command | Result | Scope and evidence |
| --- | --- | --- |
| `mvn test` | **PASS** | Root reactor `BUILD SUCCESS`; all 61 modules completed without failed/error test summaries in `1:34`. Surefire/component/unit tests ran; this command does not run Failsafe `*LiveIT` cases. |
| `python3 -B kybernetes/participants/python/test_kybernetes_participant.py` | **PASS** | `Ran 7 tests`; 0 failures/errors. Exact field-set, malformed/duplicate JSON, untrusted Central, identity mismatch, restricted grant and offline expiry checks. |
| `mvn -pl kybernetes/kybernetes-central -am -Dit.test=KybernetesDistributedControlPlaneLiveIT -Dfailsafe.failIfNoSpecifiedTests=false verify` | **PASS** | Failsafe `1` test, `0` failures, `0` errors, `0` skipped; test time `87.88 s`; reactor `BUILD SUCCESS`. Only the named new Failsafe case was selected; this is not a full repository `mvn verify`. |

## Live process observations

The targeted LiveIT exercised the following real boundaries:

- Themis Central/Satellite policy, OIDC identity verification and Passport issue/revocation with two Themis Central processes.
- Two active Kybernetes CentralEngine JVMs sharing the real PostgreSQL HA pair and two independent Agent hosts with separate identities/incarnations.
- Verified HTTPS requests to both Central endpoints using SAN-checked TLS; Java JGroups CP-Mesh notices were source-validated and triggered Agent state polling.
- A long-running Python standard-library participant registered, heartbeated, reported, validated the exact 16-field state, maintained local denial without a current grant, and continued polling Central B while Central A was stopped.
- Production Echo sender, Themis operation PEP, authenticated service-observation HTTPS route, Log-Central receiver, source-signature verification, asynchronous admission, synchronous acknowledgement and signed-provenance persistence. The process test observed a Passport revocation denial and recovery after a renewed Passport and supervised Log-Central restart.
- The two-Central `kybernetes` heartbeat assessment and the configured Echo synchronous, asynchronous-admission and persistence assessments reached `AVAILABLE` before the Python assertion.

The LiveIT deliberately did not claim a normal-work grant: no operational target was installed, and the host gate returned `DENIED`. This is a fail-closed control result, not evidence that granted normal processing succeeds.

## Verification not discharged

Test Plan `000.003` remains a candidate for independent review; this report does not accept or supersede it. The LiveIT is a healthy-path and bounded Central-failure integration proof, not a substitute for the remaining integration or System cases. In particular:

- `THEMIS-RECOV-0004` and `LOGGING-SYSTEM-0002` remain **UNRESOLVED**: no actual global halt/hold handoff, shared-authority partition, stale-clearance attack, rejoin-after-missed-clearance or admitted-work resumption was exercised.
- `KYBERNETES-HALT-0001/0002`, `KYBERNETES-CONTROL-0001`, `KYBERNETES-PERMISSION-0001`, `KYBERNETES-RECOVERY-0001`, `KYBERNETES-STATE-0001/0002`, `KYBERNETES-CACHE-0001`, `KYBERNETES-TARGET-*`, `KYBERNETES-RECONCILE-0001`, `KYBERNETES-INGRESS-0001`, and the `KYBERNETES-SERVICE-0001` fault vectors were not completed by this test.
- PostgreSQL synchronous replication was positively established, but PostgreSQL promotion/failover and the production HA-selected writer path were not exercised. Test configuration used a direct writer endpoint.
- The test used one embedded Log-Central runtime; it did not establish a clustered multi-Log-Central deployment, optional viewer path, or production Kleio `AuditEvent` capture.
- The standalone Themis-to-Kybernetes `ControlSignalSink` remains an in-process port. No authorised cross-process signal transport was available or introduced.
- The reported 16-field response remains qualified against the plan’s unexplained “17-key” wording; no seventeenth field was inferred.
- The environment did not contain production endpoint, certificate, Passport, database-writer or multi-host provisioning. The example property files are templates, not a deployed production topology.

No `FAIL`, `TIMEOUT` or `STALLED` outcome occurred in the three commands above. No full repository `mvn verify`, full System suite or independent Solution Architect acceptance was performed.

## Repository-state qualification

The final `git status --short` showed the three pre-existing staged DesignNote changes and all continuation changes unstaged. The staged diff SHA-256 for `docs/design/DesignNote-Participant-Action-and-Interpreted-Processing-Architecture.md` remains `64973c13b8f7c65db2c934686fed83aa61cd7d55072b1257afe608552ab8db44`. `git diff --check` reported trailing whitespace only in those three pre-existing staged DesignNote files; they were left unchanged under the explicit preservation instruction.