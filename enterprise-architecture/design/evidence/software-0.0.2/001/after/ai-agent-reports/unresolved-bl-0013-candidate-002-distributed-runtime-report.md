Report-Produced-At: UNRESOLVED

Known time context: 2026-12-15 12:32 local was supplied with the assignment; timezone/offset and seconds were unavailable. This is not an attributable completed-report timestamp.

Event source: The system timestamp for completed report emission was not exposed in attributable form. Preserve the unresolved event and filename prefix for Solution Architect treatment; do not infer a replacement time.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Junie continuation report — BL-0013 Candidate 002 distributed runtime

**Task** · [Continuation Task](../../before/ai-agent-tasks/unresolved-bl-0013-candidate-002-distributed-runtime-continuation-task.md)  
**Test Report** · [Distributed runtime Test Report](../test-reports/unresolved-bl-0013-candidate-002-distributed-runtime-test-report.md).  
**Branch / HEAD** · `feature/BL-0013-kybernetes-control-plane-initial-implementation` / `137d79165f98539beee44b5faa6906d692894158`.  
**Target** · `software-0.0.2/001`, Candidate 002; pending and unaccepted.  
**Authority** · Architecture `1.1.42`, BL-0013 `000.004`, Test Plan `000.003`, and HCRL DR-1 through DR-8 remain unchanged.  
**Pending decision record** · [HCRL software-0.0.2/001](../../../../../../design/review/software-0.0.2/hcrl-software-0.0.2-001.pending.md).

## Outcome

Candidate 002 is returned for independent review at the requested distributed-runtime milestone. The bounded live integration test passed, but the candidate remains pending and is **not** submitted for software acceptance or architectural closure. Material System obligations and one unestablished cross-process control path remain explicit below.

## Changes in this continuation

- Added validated, runnable CentralEngine and Agent process configurations and launchers, protected TLS/Passport/identity material handling, redacted status markers, orderly owned-resource shutdown, active Central HTTPS retry, and host-local Themis composition.
- Bound Central recovery verification to the same fenced control store used by engine mutations. Central deployment configuration now explicitly maps the two Central identities, PostgreSQL HA members, Agent identities/references/capabilities, service members and trusted observers.
- Added Agent-side host Themis processing-policy SPI with default-deny behavior, fresh owner-only readiness-marker checks, a separate Echo-operation Passport source, accepted CP-Mesh notice counting, and optional injection of the existing payload-free Echo observer.
- Added bounded retry of unresolved Echo service observations and explicit Central-local registry fan-out. Central records its own heartbeat through the configured evidence source rather than inferring deployment scope from the solution name. HTTP 5xx results retain only a bounded safe error code while remaining `UNRESOLVED`.
- Added a strict standard-library Python HTTPS participant and contract tests, plus `deployment/kybernetes/` examples and process/build instructions.
- Added a Testcontainers/child-JVM LiveIT using real PostgreSQL replication, Keycloak/Themis Central/Satellite policy, two Kybernetes Centrals, two independent Agents, actual HTTPS/JGroups, Python polling/failover, Echo operation authorization and signed persistence.
- Updated `kybernetes/README.md` to document process ownership, boundaries, test evidence and residual limitations. No accepted Architecture, Backlog, Test Plan or HCRL content was changed.

## Architecture review and guardrails

This is a software-only Candidate 002 continuation; no Architecture element, new process/network boundary, external protocol, persistence authority, or external service was added. The launchers compose the already governed CentralEngine and Agent responsibilities; no Architecture release allocation or architectural disposition was inferred. The implementation preserves AX-05 (PostgreSQL authority versus transient evidence), AX-07 (Themis default-deny operation authorization), AX-08/AX-14/AX-15 (actual outcome and uncertainty distinctions), AX-10 (distributed failure as normal), and repository Invariants 6 and 7 (default deny and zero-PHI diagnostics). No unsafe fallback, PHI payload, or raw exception message was added to the participant/test status paths.

The test-only Echo Role is limited to the three existing release-governed synchronous admission, asynchronous admission and acknowledgement operation definitions. It is not a production Role, vocabulary addition or grant policy. The test-host `RepresentativeHostedProcessing` context is a fixture reused from the existing Themis live test; the Agent launcher requires a host-owned policy provider and denies hosted work when none exists.

The standalone Central launcher exposes only the existing `ControlSignalSink` for same-process composition. No governed cross-process Themis-to-Kybernetes control-signal route was found, and none was invented. Its absence is preserved as an AX-17 authority/architecture dependency for Solution Architect treatment before any claim of complete global halt/recovery integration.

## Verification

See the linked [Test Report](../test-reports/unresolved-bl-0013-candidate-002-distributed-runtime-test-report.md) for exact commands, environment, scope and outcomes. Results were:

- Root `mvn test`: **PASS**, all 61 reactor modules.
- Python participant unittest: **PASS**, 7 tests.
- Targeted `KybernetesDistributedControlPlaneLiveIT` under Maven `verify`: **PASS**, 1 test, 0 failures/errors/skips, 87.88 seconds.
- The Failsafe selection ran only the named LiveIT; no full repository `mvn verify` or complete Test Plan/System run is claimed.

## BL-0013 acceptance-criteria mapping

| Criterion | Status | Candidate evidence / limitation |
| --- | --- | --- |
| AC-1 — Boot and register | **PARTIAL** | Two Centrals and two independent Agents booted and registered with separate Themis identities; no active target was installed, so permitted normal host work and its first successful operation were not demonstrated. |
| AC-2 — Registry integrity | **NOT VERIFIED** | The LiveIT did not exercise duplicate/stale incarnation, concurrent registration, expiry/restart, or full Central outage followed by fresh registration. |
| AC-3 — Heartbeat and status | **PARTIAL** | Live heartbeat/observation/state reads and peer notices ran; partition, stale evidence, timeout discrimination and local-hold behavior were not exercised. |
| AC-4 — Authorised processing control | **PARTIAL** | Themis Echo operation PEP allowed, then denied after Passport revocation and allowed again after reissue. Kybernetes normal work remained denied because no target/grant was installed; wrong-scope, expired-grant and positive work admission were not exercised. |
| AC-5 — HA authoritative persistence | **PARTIAL** | Two Centrals shared a synchronously replicated PostgreSQL pair and Echo events were signed and persisted. PostgreSQL promotion, competing durable transitions, ambiguous commit and stale-replica reconciliation were not tested. |
| AC-6 — Distributed state | **PARTIAL** | Real JGroups notices triggered Agent polls; Python continued through Central A loss using Central B. Isolated-host grant continuation/expiry and verified rejoin with active permission were not exercised. |
| AC-7 — Essential-service qualification | **PARTIAL** | Healthy synchronous, asynchronous-admission and persistence evidence plus both Central heartbeats reached `AVAILABLE`. Partial-capacity, observer-quorum loss and each service failure vector remain outstanding. |
| AC-8 — Global hold and system halt | **NOT VERIFIED** | No authoritative Themis integrity failure, PostgreSQL pair loss, global hold, database-independent halt or recipient enforcement scenario was run. |
| AC-9 — Verified restoration | **PARTIAL** | Echo Passport revocation denied the operation; renewed authority restored it after a supervised Log-Central restart. Cause-specific global recovery, concurrent control changes and fresh granted host work were not tested. |
| AC-10 — Management and security | **PARTIAL** | OIDC/Passport identity, Themis PEP, authenticated HTTPS, Java CP-Mesh and Python polling were live. OAM target revision, Metrics, scope-disclosure negative cases and management rollback were not exercised. |
| AC-11 — Essential diagnostics and independence | **NOT VERIFIED** | The LiveIT did not isolate Mneme/Mnemosyne or demonstrate essential control/recovery while ordinary synchronous Echo and PostgreSQL were unavailable. |
| AC-12 — Evidence and scope | **PARTIAL** | Exact-candidate reports and bounded regression/integration evidence are retained. The complete Test Plan/System set, full repository `mvn verify` and acceptance disposition remain outstanding. |
| AC-13 — XML validation and dynamic activation | **NOT VERIFIED** | No OAM XML declaration, Synkrisis validation, activation, rejection or immutable target history was exercised. |
| AC-14 — Target, cache and readiness | **NOT VERIFIED** | No active target, readiness transition, stale cache partition, Ergon requirement or representative ingress during `STARTING` was tested. |
| AC-15 — Concurrent revisions and rollback | **NOT VERIFIED** | No concurrent target activation, ambiguous activation response, PostgreSQL failover during transition, or authorised rollback was tested. |

The pre-existing staged DesignNote diff remains unchanged (SHA-256 `64973c13b8f7c65db2c934686fed83aa61cd7d55072b1257afe608552ab8db44`). New source, documentation and evidence remain unstaged. No commit, push, release transition or acceptance is authorised or performed.

## Residual obligations for independent review

- Execute the remaining Test Plan `000.003` integration vectors and the owning System cases `THEMIS-RECOV-0004`, `LOGGING-SYSTEM-0001` where applicable, and `LOGGING-SYSTEM-0002`. The LiveIT covers healthy process interoperability and one-Central continuation, not shared-authority partition, actual global halt/hold propagation, missed-clearance rejoin, permitted normal-work execution or full System ingress/egress.
- Exercise actual PostgreSQL promotion/failover, competing Central writes, ambiguous commit outcomes, target activation/rollback, local/remote hold/halt, stale clearance, full Echo impairment, viewer-loss vectors, and independently observed service-wide recovery. These remain unexecuted or only partially covered by component tests.
- Establish or adjudicate an authorised cross-process Themis `ControlSignalSink` integration before treating standalone Themis Central and Kybernetes Central processes as a complete global-control path. No new transport is authorised by this continuation.
- Provide production HA-writer routing, network membership, SAN certificates, identity/Passport provisioning, least-privilege DDL/bootstrap authority and deployed host supervision. The checked-in `.example` properties are not credentials or a production deployment.
- Preserve the unresolved 16-versus-17 response-field qualification, report/task event timestamps, Test Plan standing, existing deferrals and any remaining System prerequisites for Solution Architect disposition. No seventh/seventeenth response field or software acceptance is inferred.