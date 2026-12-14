Report-Produced-At: 2026-12-14T09:32:53.733329985Z

Report timestamp source: `date -u` was invoked immediately before Report emission; the UTC filename prefix is derived from that same observation.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0013 Candidate 002 — documentation correction report

**Target** · `software-0.0.2/001`  
**Task** · [20261214T091431Z documentation-corrections Task](../../before/ai-agent-tasks/20261214T091431Z-bl-0013-candidate-002-documentation-corrections-task.md)  
**Finding authority** · [Codex consolidated independent assessment](20261214T090718Z-bl-0013-candidate-002-combined-review.md), D1–D5 and I1–I5.  
**Prior report** · [20261214T080553Z documentation report](20261214T080553Z-bl-0013-documentation-report.md).  
**Result** · The five material documentation findings are corrected. Candidate 002 remains pending and unaccepted; the documentation checkpoint and development hold remain for Solution Architect review. No implementation was resumed.

## Dispositions to Codex findings

| Finding | Documentation disposition |
| --- | --- |
| **D1 — Restricted essential processing** | `EssentialProcessingPermission` now describes its method reference as a proposal only; no production installation was found, and Themis Central discovers a provider with deny fallback. The documentation explains that the single Boolean cannot differentiate narrow essential work from routine repository, Passport and Role operations if wired to the common gate; readiness has a separate path and the gate still depends on repository authority. `HostProcessingGate` and the README document stale `essentialDesignated` state after `applyAuthority`, `applyNoTarget` and `withdrawGrant`, plus `NORMAL` scope admitting `ESSENTIAL`. No deployed authorization bypass is established or claimed. |
| **D2 — HTTP CP-Mesh interoperability** | `KybernetesHttpStateClient` and `KybernetesAgent` now state that Central emits 16 state fields while the Agent accepts exactly 14; `operationalStatus` and `essentialServices` cause `STATE_RESPONSE_INVALID`, integrity hold and no grant/recovery application. The Java HTTP participants are explicitly not interoperable. Documentation also covers lost `recoveryVerified` on expired/rejected grants, the no-grant limitation and the fact that a local halt latch does not fence Central grant issuance. No producer, parser or wire contract changed. |
| **D3 — Operational status and Synkrisis** | `OperationalStatus`, `SynkrisisAssessment` and `EssentialServiceAssessor` distinguish Current-State, Operational-Target-State, target satisfaction, overall service status and host processing permission. The docs state that the assessor carries but ignores `controlState`, so `OPERATIONAL` can coexist with a hold, and that `NO_TARGET` precedes service-loss assessment. The README identifies incomplete AC-7 evidence qualification and service-status limitations without describing them as fully operational. |
| **D4 — Themis/audit recovery** | `ThemisCauseCatalogue`, `ThemisCauseResolutionVerifier`, `ThemisIntegrityRestorationEvidence` and the Recovery README section identify all six audit-related causes as unresolved because Kybernetes has no qualified current observation of capture-function success—not because a Themis/Kleio recovery declaration is missing. Individual occurrence acknowledgement and operational recovery are distinguished, per-cause effects are preserved, Satellite evidence is described as time-bounded participation only, and the AX-07 narrow bootstrap/recovery journal remains operational continuity with later Kleio reconciliation, not a second audit store. The README records cause-path attribution, delayed-probe freshness and incomplete Themis-to-Kybernetes handoff limitations. |
| **D5 — Directive freshness and PostgreSQL probe bounds** | `ControlDirective` documents syntax/range validation rather than monotonic receiver ordering; `HostProcessingGate` documents local epoch ordering, same-epoch receipt-time refresh and the absence of issuance-age, sequence, restart and demonstrated replay guarantees. `PostgresMemberProbe` and the README state that SQL timeouts begin after connection acquisition, which depends on the supplied `DataSource`; acquisition failures become unreachable/`UNKNOWN` and can contribute to pair-loss qualification without proving member loss. |

## Exact files and documentation sections changed

Source Javadoc changed only in these 12 Java files:

- `kybernetes/kybernetes-agent/src/main/java/net/fhirfactory/harmonia/kybernetes/agent/control/EssentialProcessingPermission.java` — class integration status and permission-scope documentation.
- `kybernetes/kybernetes-agent/src/main/java/net/fhirfactory/harmonia/kybernetes/agent/control/HostProcessingGate.java` — class, authority/no-target/grant withdrawal, integrity-clear, halt latch/confirmation and essential-designation documentation.
- `kybernetes/kybernetes-agent/src/main/java/net/fhirfactory/harmonia/kybernetes/agent/KybernetesAgent.java` — `pollNow` recovery-proof conditions.
- `kybernetes/kybernetes-agent/src/main/java/net/fhirfactory/harmonia/kybernetes/agent/mesh/KybernetesHttpStateClient.java` — class, `pollAndApply` and `applyState` response-shape and recovery behavior.
- `kybernetes/kybernetes-api/src/main/java/net/fhirfactory/harmonia/kybernetes/api/domain/ControlDirective.java` — record and constructor validation/freshness limits.
- `kybernetes/kybernetes-api/src/main/java/net/fhirfactory/harmonia/kybernetes/api/domain/OperationalStatus.java` — status meaning and separation from control and permission.
- `kybernetes/kybernetes-api/src/main/java/net/fhirfactory/harmonia/kybernetes/api/domain/SynkrisisAssessment.java` — control-state and target-satisfaction meaning.
- `kybernetes/kybernetes-central/src/main/java/net/fhirfactory/harmonia/kybernetes/central/control/ThemisCauseCatalogue.java` — historical audit enum label and missing Kybernetes evidence qualification.
- `kybernetes/kybernetes-central/src/main/java/net/fhirfactory/harmonia/kybernetes/central/control/ThemisCauseResolutionVerifier.java` — timed participation, unresolved audit causes and individual-event semantics.
- `kybernetes/kybernetes-central/src/main/java/net/fhirfactory/harmonia/kybernetes/central/halt/PostgresMemberProbe.java` — connection-acquisition and query-timeout bounds and `UNKNOWN` outcome.
- `kybernetes/kybernetes-central/src/main/java/net/fhirfactory/harmonia/kybernetes/central/service/EssentialServiceAssessor.java` — control independence, observer qualification, survivor capacity and `NO_TARGET` precedence.
- `kybernetes/kybernetes-host/src/main/java/net/fhirfactory/harmonia/kybernetes/host/themis/ThemisIntegrityRestorationEvidence.java` — timed Satellite participation, not sufficient alone for DR-8.3 recovery.

`kybernetes/README.md` was corrected in the Recovery/cause-attribution/conditions sections, essential-processing section, Agent lifecycle and CP-Mesh state sections, Operational target/state/status section, Echo/Themis/Kleio ownership section, PostgreSQL probe section, and Known implementation gaps list. It now distinguishes producer fields from a successful exchange and reports the observed limitations without changing architectural ownership.

The only new governance artifacts are this Report and the linked Task. No other source, test, POM, schema, XSD, architecture, backlog, Test Plan, pending HCRL or accepted DR was modified.

## Verification

- **Source-only static comparison:** the saved 144-entry, pre-edit manifest verified 144/144 baseline content hashes. Java token comparison after comment removal matched **136/136** Java files (110 production and 26 test); **12** Java files had documentation-only byte changes. No Java token difference was found.
- **Executable-behavior comparison:** `javac --release 21 -g:none -proc:none` compiled 110 production sources against the same retained Maven classpath, once from the baseline and once from the current source. Both compiled successfully; the 154 generated `.class` files were byte-identical (154/154; zero differences, missing or additional classes).
- **Javadoc:** `javadoc --release 21 -Xdoclint:all -quiet` over all 110 production sources exited 0 with zero errors. It emitted two warnings for implicit default constructors in `EssentialServiceAssessor` and `PairLossQualifier`, the same two warnings in the preceding documentation report; neither constructor was added or changed merely to suppress a warning.
- **README/source correspondence:** the revised statements were checked against the matching source Javadocs and the Codex source references. The only changed non-Java path in the 144-entry baseline was the expected `kybernetes/README.md`; the other seven non-Java entries remain byte-identical.
- **Review and evidence integrity:** no edits were made to the Codex review, the earlier Junie report, pending HCRL, accepted DRs or other retained evidence. Their post-edit SHA-256 values were: Codex review `55200433183deb34b22b9be8a8cf7fb3f0a8737a275b8a7d65f321b7331dd6bb`; earlier report `eb9f3901d5c24e1224de76262577d654c9fe5b33caeb0ca962934665faf2e6fa`; pending HCRL `b2e2547f098a4df7f08c70ad2aed6d0ec90035c4cf975078105b2664155a3cf8`. No paths were staged. A direct scan of all 12 changed Java files, README, Task and Report found no trailing whitespace beyond intentional two-space Markdown hard breaks.
- **Tests and infrastructure:** no Maven suite was rerun for this documentation-only assignment. No Docker, PostgreSQL, Keycloak or other infrastructure was started. This is not a new test pass or acceptance of the candidate.

## Historical test-count reconciliation

The earlier Report's statement that one selected reactor run completed **1,444 tests** is overstated and is not supportable as a distinct-test count.

- Codex's review had 87 Surefire XML reports grouped around `2026-12-14T08:00Z`–`08:01Z`, totaling **722**, with zero failures, errors or skips. This comprised Calliope 433; Themis API/Core/Satellite/Central 7/88/33/61; Echo API 12; and Kybernetes API/Host/Agent/Central 10/7/26/45. The Kybernetes subtotal is **88**. Older report files coexisted, and file times alone did not establish another execution. There are no `TEST-*.xml` files under `**/surefire-reports/` in the current checkout.
- The earlier Junie session transcript separately records two successful executions of `mvn test -pl kybernetes/kybernetes-api,kybernetes/kybernetes-host,kybernetes/kybernetes-agent,kybernetes/kybernetes-central -am`, finishing at `2026-12-14T18:50:54+11:00` and `2026-12-14T19:01:09+11:00`. Each run's module summaries total **722**, with zero failures, errors or skips. These are two repeated executions of the suite, not 1,444 distinct tests in one run. Codex's “no second execution established” is accurate for its available XML set; the separate Junie transcript supplies evidence of the second invocation.
- The earlier Junie verification script summed per-test-class `Tests run` lines together with per-module summary lines. Each module total is already the sum of its class rows, so this method counts the same 722 cases twice and yields exactly 1,444. The prior Report presented that number as a single reactor total; it is explicitly qualified here and the prior Report/logs remain unchanged.
- The supported historical result is **722 tests per run**, with **88 Kybernetes tests per run**; the transcript records two successful runs. The exact 1,444 figure is not a distinct-test count and does not establish additional coverage.

## Additional discrepancies documented, not corrected

The README also preserves the review's supporting I1–I5 observations: service evidence does not establish observer independence or survivor capacity; same-observer equal-time conflict rejection retains a prior sample; assessment and registry freshness/caching are not consistently bounded; grant lifetime does not explicitly include service expiry; asynchronous Echo `PENDING` is admission rather than delivery; no production Kybernetes heartbeat producer exists; independent `SYSTEM_HALT` clearance is unwired and cannot be inferred from database recovery; recipients are not confirmed by publish; repeated loss/reassertion/missed or reordered clears and restart catch-up are not demonstrated; and common PostgreSQL connection failures can be qualified as pair loss. Cause rows also lack operation-path attribution, and no production Themis-to-Kybernetes recovery handoff is demonstrated.

No additional implementation discrepancy outside the Codex review was established during this documentation-only pass. All listed defects and unverified paths remain unchanged for independent review and Solution Architect disposition.

## Report amendment provenance

After initial Report emission, the verification statement was corrected: an empty `git diff --check` result does not inspect the untracked candidate files, so the Report now records the direct whitespace scan instead. The exact system timestamp of this amendment was not captured and remains **UNRESOLVED**; the original `Report-Produced-At` and filename are preserved. No substantive finding or verification result changed.

## Resulting state and stop

Documentation corrections and the required Task/Report records are returned for independent Codex verification. Existing candidate/evidence files remain untracked in the worktree and were not staged. No HCRL completion, acceptance, architecture release, commit, push or implementation resumption is claimed. Stop here pending the Solution Architect's review and separate decision on the development hold.