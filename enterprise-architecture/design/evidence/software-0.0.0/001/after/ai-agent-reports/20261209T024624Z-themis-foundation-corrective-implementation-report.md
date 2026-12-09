Report-Produced-At: 2026-12-09T02:46:24.395850Z

Event source: architecture_review_evidence.emit_record system UTC clock immediately after completed initial Report emission; field/filename synchronization is provenance maintenance.

# Implementation Report — Themis Foundation DR-11 corrective candidate

- Target: `software-0.0.0/001`, pending HCRL DR-11
- HCRL: [pending software-0.0.0/001 DR-11](../../../../../../design/review/software-0.0.0/hcrl-software-0.0.0-001.pending.md)
- Task: [Themis Foundation corrective implementation Task](../../before/ai-agent-tasks/20261209T0033Z-themis-foundation-corrective-implementation-task.md)
- Originating Backlog Items: `BL-0010/000.003` and `BL-0011/000.003`
- Candidate: [`themis-foundation-candidate-baseline.v000.002.md`](../test-reports/themis-foundation-candidate-baseline.v000.002.md)
- Aggregate SHA-256: `522ca6de3f3042af7dcc2a9203dd70a9634ef6be1e8f846611f48cbbfee79c41`
- Source base: `HEAD` `823fec9aa6586037aa03e97395628831f5cd0eb2`; 31 candidate paths (30 Central implementation/test paths plus Task); no staged or committed changes.
- Verification: [Corrective Test Report](../test-reports/20261209T024558Z-themis-foundation-corrective-test-report.md)
- Standing: implementation and verification candidate for independent review. This Report does not accept the implementation or complete the HCRL.

## Result

This is a subsequent Implementation Report emission. It preserves the initial `20261209T024154Z-themis-foundation-corrective-implementation-report.md` and the corrected-link `20261209T024319Z-themis-foundation-corrective-implementation-report.md` unchanged. The Task record's timestamp field was normalized after those emissions; this changes only its metadata bytes and the candidate fingerprint, not the implementation, tests or reported outcomes. The earlier Report emissions remain historical; this Report identifies the current candidate state.

Implemented the three Foundation corrections directed by DR-11 while preserving the original v000.001 baseline, prior Test Report, accepted Test Plan revision `000.001`, the existing Themis module boundaries and established behaviours. No dependency, Maven module, public transport, external service, Architecture release, software release, Kleio or Kybernetes implementation was added.

The solution-level authority separation is explicit: PostgreSQL persists authoritative revision and eligibility state; the existing `MandatoryAuditCapture` contract supplies a controlled confirmation boundary; the protected journal remains Bootstrap source evidence and never substitutes for authoritative audit acknowledgement. The controlled test provider establishes only Themis behaviour at the port, not production Kleio ownership/import or Kybernetes global control.

## Correction-to-implementation trace

| Correction | Implementation and failure behaviour | Verification |
|---|---|---|
| Bootstrap reconciliation | `ThemisBootstrapRepositoryLoader` reads `latestCommitted()`, preserves the original operation, exact content and authorized actor, and records eligibility only after protected completion occurrence evidence and `MandatoryAuditCapture` confirmation. `CentralAssembly` reconciles a committed-but-ineligible revision only with the protected initial content and identity evidence; missing or incompatible inputs fail startup through `BootstrapEligibilityUnresolvedException`. No eligible authority means no operational readiness. | Real PostgreSQL commit with withheld evidence; production process restart and peer remain failed; an ineligible identity fails; the same operation is reconciled, one revision remains, then startup succeeds. Existing Bootstrap restriction and operational-mode denial tests reran. |
| Eligibility/publication | `JdbcPolicyRepositoryStore` adds `themis_policy_revision_eligibility` with revision FK, unique operation and occurrence IDs, and confirmation time. `confirmEligibility` locks the exact revision row, checks operation and digest/revision correlation, requires an eligible predecessor, commits one durable row, and recognizes a matching replay. `current()` exposes latest eligible state; `latestCommitted()` is reserved for reconciliation. A new operation cannot advance a pending head; same-operation retry remains idempotent. `PolicyRepositoryManagementService.load` captures exact `operationId:revision` evidence and persists eligibility only after confirmation; unconfirmed completion remains committed but unpublished. Snapshot/signing/heartbeat/Satellite readers use eligible authority, and the management endpoint returns `REVISION_ELIGIBILITY_PENDING` for blocked progression. | Real PostgreSQL wrong-operation and wrong-revision rejection; matching receipt stored with operation/revision; `ALREADY_CONFIRMED` replay; later load blocked; previous eligible N signed/observed by both JVMs and Satellite while N+1 waits; N+1 activation only after confirmation; audit outage leaves prior eligibility intact but withholds a new snapshot. |
| HA loss and signalling | `CentralConfiguration` accepts optional `database.memberJdbcUrls` only as two distinct PostgreSQL endpoints. `PostgresMemberProbe` independently checks each endpoint, treats SQLState class `08` as unreachable and preserves timeout/authentication/other uncertainty as indeterminate. `RepositoryAuthorityProbe` re-verifies effective repository content/digest and classifies `AVAILABLE`, `NO_ELIGIBLE_REVISION`, local `UNAVAILABLE`, `INTEGRITY_FAILURE` and `HA_PAIR_LOST`. `CentralOperationalGate` withholds locally for one-member failure/uncertainty, requests `HOLD_GLOBAL` only for confirmed corruption, and requests `SYSTEM_HALT` only after both member probes independently establish loss. Readiness reports eligibility and pair-loss facts; each gate call rechecks restoration. | Unit probe/gate controls plus live PostgreSQL pair tests: `[UNREACHABLE, REACHABLE]` produced no halt; `[UNREACHABLE, UNREACHABLE]` produced a `SYSTEM_HALT` request; malformed persisted content through the running Central produced local withholding and `HOLD_GLOBAL`; restored repository and permission were checked separately. |

## Affected acceptance criteria and conformance

- `BL-0010 AC-5`: committed and effective state are separate; exact revision eligibility is durable and blocks later commits until confirmed; publication stays on the latest eligible revision through multi-Central and failover paths.
- `BL-0010 AC-8`: restricted Bootstrap identity remains verified; initial commit/restart/peer readiness is withheld until exact operation evidence is reconciled; Bootstrap privilege remains unavailable in operational mode.
- `BL-0010 AC-9`: protected journal, mandatory audit confirmation, local withholding, distinct integrity/pair-loss signals and restoration gating are exercised. Q3 production acknowledgement ownership and receipt binding remain open.
- `BL-0011 AC-3/5`: existing governed vocabulary and release-content semantics are unchanged; repository snapshots continue to carry the effective revision. No BL-0011 vocabulary authority was expanded.
- Relevant canonical axioms: AX-05, AX-07, AX-10, AX-14 and AX-15. The implementation uses PostgreSQL as authoritative state, withholds before unresolved evidence becomes authority, keeps local failure distinct from global loss, preserves the `COMMITTED`/`ELIGIBLE`/`EFFECTIVE` distinctions and does not infer a result from an uncertain operation. Review of the authoritative source material occurred after the code changes (see qualifications); no architectural conflict was identified.
- Defensive behaviour covers duplicate operation replay, wrong acknowledgement correlation, audit refusal/exception, invalid Bootstrap identity/content, pending-head contention, missing/partial/duplicate HA configuration, unreachable/auth-failed/timed-out probes, corrupt persisted content and restored-but-unpermitted operation.
- New public types and operations carry responsibility, boundary and failure documentation. Schema changes are limited to the required eligibility relation. No PHI or credentials are introduced into diagnostics. Test and control providers remain test-only.

## Verification result

The root `timeout 300s mvn test -B` run succeeded across 52 modules: 605 unit/component tests in 58 class summaries, zero failures/errors/skips. `mvn verify -pl themis/themis-central -am -B` reran the 605-test Themis reactor and passed all six live Failsafe scenarios. The unique candidate result is 605 unit/component tests plus six live integration scenarios; the verify rerun is not added a second time. Exact case mapping, six process/infrastructure boundaries and the fixture limits are in the [Test Report](../test-reports/20261209T024558Z-themis-foundation-corrective-test-report.md).

The Solution Architect's bounded waiver permits these supplemental checks to be reported under existing parent Test Plan cases by executable identifier. The Test Plan is unchanged; no supplemental stable-vector IDs or independent stable-vector PASS are claimed.

## Qualifications and unresolved matters

1. **Pre-implementation source review sequence:** the issue required authoritative HCRL, request/review, Backlog, Test Plan, Implementation Guide and Software Development Praxis reads before code changes. The plan summary was not a substitute; these sources were directly reviewed only after substantive implementation. They revealed no architectural conflict, but the sequencing does not satisfy the issue instruction. This deviation is explicitly submitted for Solution Architect review; no retroactive compliance is claimed.
2. **Q3 production authority:** the existing audit boundary and exact occurrence/operation/revision correlation are tested with controlled ports. The reconciliation owner, production Bootstrap acknowledgement authority and downstream receipt binding remain unresolved; no production Kleio capture/import is claimed.
3. **Control-plane boundary:** the test provider observes Themis `HOLD_GLOBAL`/`SYSTEM_HALT` requests only. No Kybernetes distribution, clearance or partition/rejoin behaviour is demonstrated.
4. **Recovery evidence:** the live recovery process uses the permitted fresh-store fixture with selected operations reseeded, not physical restoration of the original PostgreSQL backup. The full-system `THEMIS-RECOV-0004` remains deferred.
5. **Carried qualifications:** Q1, Q2, Q4 and Q5 retain their recorded standing; the prior `AUTHORITY_UNAVAILABLE` observation remains unreproduced and unresolved; broader audit coverage remains limited; `THEMIS-FACT-0004`, `THEMIS-FLOW-0001`, `THEMIS-AUDIT-0003`, `THEMIS-RECOV-0004` and `THEMIS-INTEROP-0001` remain deferred.
6. **Temporal precision:** the user issue supplied Task time only to the minute, with seconds unavailable; no seconds were guessed. The Solution Architect's bounded waiver response timestamp was not retained and remains unresolved. The report event time is emitted separately by the evidence writer.

No release was allocated. The maintained Test Plan, accepted Architecture, original baseline and historical report remain unchanged. The pending HCRL DR-11 is updated only with application facts and the attributable waiver; Solution Architect acceptance remains outstanding.