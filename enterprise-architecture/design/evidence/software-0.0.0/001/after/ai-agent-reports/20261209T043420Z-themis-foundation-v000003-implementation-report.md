Report-Produced-At: 2026-12-09T04:34:20.722096Z

Event source: architecture_review_evidence.emit_record system UTC clock immediately after completed initial Report emission; field/filename synchronization is provenance maintenance.

# Implementation Report — Themis Foundation v000.003 corrective closure

- Target: `software-0.0.0/001`, pending HCRL DR-11
- HCRL: [pending software-0.0.0/001 DR-11](../../../../../../design/review/software-0.0.0/hcrl-software-0.0.0-001.pending.md)
- Task: [v000.003 corrective closure Task](../../before/ai-agent-tasks/unresolved-themis-foundation-v000003-corrective-closure-task.md)
- Originating Backlog Items: `BL-0010/000.003` and `BL-0011/000.003`
- Candidate: [`themis-foundation-candidate-baseline.v000.003.md`](../test-reports/themis-foundation-candidate-baseline.v000.003.md)
- Aggregate SHA-256: `60cff59bbc50023c2bf1e30f1e079768894f3b724d01d9e87143fe6e761a2816`
- Parent candidate: v000.002, aggregate SHA-256 `3d67fb4141009916f4baf4a7057fc5769f06037ec228f7c3383f8ef6e8f36508`
- Verification: [v000.003 Corrective Test Report](../test-reports/20261209T043323Z-themis-foundation-v000003-corrective-test-report.md)
- Standing: implementation and verification candidate for independent review. This Report does not accept the implementation or complete the HCRL.

## Result

Corrected the PostgreSQL connection-failure classification defect and added the missing committed-but-ineligible revision scenario across Central restart and real synchronous PostgreSQL promotion. The established Bootstrap correction and eligibility implementation were preserved; no eligibility source, schema, transaction or operation semantics were changed for this task.

## Correction-to-implementation trace

| Correction | Implementation and failure behavior | Verification |
|---|---|---|
| PostgreSQL HA-pair failure classification | `PostgresMemberProbe` no longer equates every SQLState class `08` error with member loss. Timeouts remain `INDETERMINATE`; `SSLException`/`CertificateException` produce `TLS_FAILED`; SQLState class `28` produces `AUTHENTICATION_FAILED`; server ErrorResponse and known startup-rejection SQLStates produce `CONNECTION_REJECTED`. `UNREACHABLE` requires both a class-`08` SQLState and a nested `ConnectException`, representing an observed TCP connection refusal. Other connection/driver failures remain `INDETERMINATE`. `RepositoryAuthorityProbe` continues to establish `HA_PAIR_LOST` only from two independent `UNREACHABLE` observations; the existing gate continues to withhold locally for other failures, request `HOLD_GLOBAL` for confirmed corruption, and request `SYSTEM_HALT` only for established pair loss. No HA coordinator or Kybernetes behavior was introduced. | pgjdbc protocol-responder tests and real PostgreSQL 16.5 plain/TLS containers cover refusal, valid access, authentication rejection, SSL-mode rejection, certificate verification failure, one unavailable plus one reachable member and confirmed pair loss. Gate tests assert local withholding, no halt for rejected/uncertain observations and the distinct corruption signal. |
| Ineligible revision across restart/failover | No production eligibility implementation changed. `CentralProcessPlanLiveIT` now commits revision 5 with audit acknowledgement withheld while revision 4 remains effective, restarts Central B, confirms both independent JVMs and the authority snapshot reader remain on 4, and blocks a competing revision. It then promotes the synchronous standby while revision 5 remains ineligible, restarts both Central JVMs against the promoted authority, verifies revision 5 remains committed but absent from eligibility, and blocks another commit. Replaying the exact operation after clearing the hold produces one eligible row; both Centrals and the authority reader then observe revision 5. `CentralProcessHaSupport` adds operation-specific eligibility-row counting for these assertions. | The complete Central process scenario passes against real PostgreSQL primary/standby and independent Central JVMs. Signed snapshot requests remain at 4 while pending; the JDBC authority snapshot source remains at 4 and advances only after acknowledgement. Existing Satellite live verification continues to cover eligibility-bounded distribution; no new Satellite production code was needed. |

## Defensive behavior and implementation quality

- Failure classification preserves uncertainty rather than promoting timeouts, authentication/TLS failures, rejected connections, socket closes, DNS failures or unspecified SQLState class `08` into pair-loss evidence.
- The pair-loss control rule remains limited to two separately configured member probes. Confirmed authoritative corruption remains separate from connectivity and retains `HOLD_GLOBAL`; local connection failure withholds the affected operation.
- The new result enum and public probe entry point carry responsibility and outcome documentation; focused tests use bounded local socket responders, and the live fixture uses bounded connection/socket timeouts and explicit database readiness.
- The change adds no production dependency, module, persistence schema, process, protocol or network boundary. `themis-central/pom.xml` only updates the documented live-scenario count. Existing Themis package/module boundary tests ran as part of the full reactor.
- The accepted Test Plan revision `000.001` is unchanged. Supplemental checks are reported only under existing parent cases and actual executable identifiers pursuant to the Solution Architect's bounded waiver; no stable-vector registration or independent stable-vector PASS is claimed.

## Affected acceptance criteria and architectural conformance

- `BL-0010 AC-5/9` and DR-11 HA-failure criteria: only independently established unreachability of both members permits pair-loss classification; uncertain or rejected connectivity remains local withholding, and confirmed corruption remains a separate control signal.
- `BL-0010 AC-5` and DR-11 eligibility/restart/failover criteria: revision N+1 remains durably committed but ineligible through Central restart and PostgreSQL promotion; N remains effective until exact mandatory acknowledgement; reconciliation is correlated and yields one eligibility row.
- Relevant axioms remain `AX-05`, `AX-07`, `AX-10`, `AX-14` and `AX-15`: PostgreSQL remains authoritative; evidence gates authority; local failure is distinct from global loss; uncertain access fails closed without asserting member loss. No architectural conflict or new architectural decision was found. No Architecture or software release was allocated.
- No changes were made to accepted module ownership, Calliope/API/Core/Satellite boundaries, PostgreSQL Central-only responsibility, external interoperability, persistence authority, accepted Architecture, BL-0010/BL-0011 scope or HCRL dispositions.

## Verification result

The final candidate passed `timeout 300s mvn test -B` across 52 reactor modules with 609 unit/component tests and zero failures/errors/skips. `timeout 540s mvn verify -pl themis/themis-central -am -B` passed the same 609-test Themis reactor rerun plus all seven live Failsafe scenarios. The unique candidate result is 609 unit/component tests plus seven live scenarios; Maven reruns are not double-counted. Focused probe/control tests, the real PostgreSQL probe test and the independent-Central restart/promotion test also passed. Exact commands, scenario identifiers, outcomes and qualifications are in the [Test Report](../test-reports/20261209T043323Z-themis-foundation-v000003-corrective-test-report.md).

The evidence-layout checker `python3 enterprise-architecture/tooling/architecture_review_evidence.py --version software-0.0.0 --iteration 001` returned `FAIL` for six inherited historical event-field/prefix errors: three prior Reports lack `Report-Produced-At`, two prior Tasks lack `Task-Issued-At`, and the prior corrective Task filename prefix lacks seconds (`20261209T0033Z` versus the validator's expected `20261209T003300Z`). The current Task is reported `UNRESOLVED` by the checker because its exact issue-entry timestamp and filename prefix are unavailable; they are explicitly preserved as unresolved. The checker reports layout and recorded event/prefix correspondence only and does not assess semantics or acceptance. No historical records or timestamps were rewritten or guessed.

## Qualifications and unresolved matters

1. The v000.002 manifest supplied the parent fingerprint. Its 31 paths were rehashed after this task's edits: exactly five parent hashes differ, all among the intended member-probe/gate/process-test changes. The exact pre-edit working-tree bytes were not captured before the first edit; no pre-edit state verification is claimed. No other parent-manifest mismatch was observed in the later comparison.
2. The current issue supplied local issue time to the minute only; the attributable instruction-entry instant, seconds and explicit offset are not retained. The Task time and filename prefix remain `UNRESOLVED`; no replacement time was inferred.
3. The previously disclosed source-review sequencing deviation remains in the v000.002 reports/HCRL history and is not retrospectively corrected. The existing Q1–Q5 qualifications remain unchanged.
4. The unreproduced `AUTHORITY_UNAVAILABLE` observation, limited/partial audit vectors, fixture-based recovery qualification and five deferred System Tests remain as recorded. Controlled audit and control providers prove Themis behavior at their local boundaries only; no production Kleio capture/import, Kybernetes distribution/clearance, partition/rejoin, or downstream integration is claimed.

The candidate is ready for independent review only. HCRL DR-11 remains pending Solution Architect acceptance. No staging, commit, push, merge, branch transition or release allocation was performed.