<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->
# Report — BL-0013 Candidate 003 Completion Direction (continuation)

| Field | Value |
| --- | --- |
| Target | `software-0.0.2/001`, BL-0013 v000.004, Test Plan 000.003, DR-1–DR-8 (unchanged) |
| Architecture | 1.1.42 (unchanged; no release allocation) |
| Task | [`unresolved-bl-0013-candidate-003-completion-direction-task.md`](../../before/ai-agent-tasks/unresolved-bl-0013-candidate-003-completion-direction-task.md) |
| Report-Produced-At | **UNRESOLVED**: no attributable system emission timestamp is available to the agent, so the filename prefix is unresolved. Evidence logs in this Report carry their own recorded UTC `STARTED`/`COMPLETED` values. |
| Standing | Engineering facts only. **The Candidate 003 completion gate is NOT satisfied.** Not a request for independent review, and not acceptance. |
| Git | Branch `feature/BL-0013-kybernetes-control-plane-initial-implementation`, HEAD `137d79165f98539beee44b5faa6906d692894158`. No stage, commit, push, tag, merge, branch change, restore or stash. |

## 1. Staged-diff fingerprint investigation (read-only)

These are the read-only Git commands used: `git diff --cached --name-status`, per-file `git diff --cached -- <path> | sha256sum`,
`git ls-files -s`, `git ls-files --debug` and `git cat-file -s/-p`. No index, DesignNote or working-tree file was modified.

| Value | Independent review (G) | Current |
| --- | --- | --- |
| `.git/index` SHA-256 | `a22342f5…7f52` | `d767736f6f521f0e998bafcdf03c96e5f5e120561833d84eb585d3865e136e8d` |
| Staged diff SHA-256 (`git diff --cached`; identical with `--binary`) | `77fb8690…f974` | `aca6deb73ce5185b0098e15e573c582bdcadf1c2abc0a31e18abd8fb5b9dcdcb` |

The staged set consists of four added files under `docs/design/`:

| Path | Index blob | Per-file staged diff SHA-256 | Index entry written (ctime, UTC) |
| --- | --- | --- | --- |
| `DesignNote-Participant-Action-and-Interpreted-Processing-Architecture.md` | `0367b033` (6 bytes, `$END$`) | `64973c13…db44`, **matching** the review's recorded value | 2026-12-14T23:39:55Z |
| `DesignNote-HCIM-Patient-Composite-Element.md` | `812e1fef` (19,228 bytes) | `5fa4a3c8…d959` | 2026-12-15T23:21:40Z |
| `DesignNote-HCIM-PractitionerRole-Composite-Element.md` | `ce3fc99e` (31,307 bytes) | `9329a4a2…cdda` | 2026-12-15T23:22:02Z |
| `DesignNote-HCIM-Encounter-Composite-Element.md` | `0367b033` (6 bytes, `$END$`) | `25a3ea4c…be4c` | 2026-12-15T23:22:14Z |

**Precise difference.** The independent review was produced at 2026-12-15T22:26:39.886998Z. All three HCIM DesignNote
index entries were written between 23:21:40Z and 23:22:14Z, about 55 minutes later. Only the Participant entry
predates the review, and it is byte-identical to the reviewed state. The change in the staged-diff fingerprint is
therefore fully explained by the staging of the three HCIM DesignNotes after the review. The Encounter entry stages the
same 6-byte `$END$` placeholder blob as the Participant entry, and its working-tree file (modified 2026-12-15T23:22:23Z)
now differs from that staged blob by 1,106 inserted lines. The Patient and PractitionerRole working-tree files match
their staged blobs. None of these paths is part of the Candidate 003 source manifest.

**Attribution: UNRESOLVED.** No agent command recorded in this session's history ran `git add` or any other index
mutation. The actor that wrote these entries (human, IDE or another tool) cannot be established from Git metadata. The
index and these files remain exactly as found, for Solution Architect treatment.

## 2. Maven `verify` timeout investigation

The earlier attempt was `JAVA_HOME=…java-21 timeout 600s mvn -B verify`, recorded in log `20261216T034603Z-candidate-003-final-solution-jdk21-verify.log`
(15,294 lines).

- Up to the cut-off, the log shows continuous meaningful progress. All `kybernetes-central` unit classes passed, then
  `KybernetesDistributedControlPlaneLiveIT` 1/1 in 95.49 s and `TargetRevisionStoreLiveIT` 6/6.
- The run was cut off in `HostLocalThemisAuthorisationLiveIT`'s `@BeforeAll`. Keycloak 26.0.0 (`start-dev --import-realm`)
  had started, and Testcontainers was within its normal 120-second OIDC discovery wait.
- **Classification: TIMEOUT of the outer 600-second wall bound, not a STALL.** The solution-wide verify runs many
  Docker-backed live ITs sequentially, so a single 600-second bound is insufficient for it, and the run is not a
  hang. Environment: Docker 29.1.3, 24 CPUs, 64 GiB.
- Approach adopted, consistent with AGENTS.md §5.1: run module-scoped `verify` executions with explicit `-Dit.test`
  selection and their own bounds, with each execution's command, start and completion retained in its log.

Running the interrupted class in isolation exposed a **genuine FAIL** that the timeout had hidden:

| Log | Result |
| --- | --- |
| `20261216T082503Z-candidate-003-hostlocal-themis-keycloak-live-verify.log` | FAIL 1/7: `revocationIsEnforcedOnBothHostRolesAndReissueRestores`, "Agent host work initially permitted" |
| `20261216T082714Z-…-diagnostic.log` | Diagnostic: decision `THEMIS_DENY` |
| `20261216T082920Z-…-diagnostic-2.log` | Diagnostic: Agent Satellite `OPERATIONAL`, direct Themis decision `INDETERMINATE / AUTHORITY_UNAVAILABLE` |
| `20261216T083202Z-candidate-003-hostlocal-themis-keycloak-live-verify-2.log` | **PASS 7/7**, 0 failures/errors/skips, 71.11 s, `EXIT_CODE=0`; failsafe summary appended |

**Root cause (test fixture).** `HostLocalThemisSatellite` correctly reports any non-Kybernetes context as
`FactsStatus.UNAVAILABLE` unless the host supplies an independent host-owned facts source. The IT registered its
representative hosted-processing context but composed the Agent Satellite without such a source, so Themis produced
`AUTHORITY_UNAVAILABLE`, and the Kybernetes `HostProcessingGate` correctly failed closed with `THEMIS_DENY`.

**Correction.** The IT now composes the Agent Satellite with a host-owned facts source, `hostedWorkFacts`. It
establishes the host location itself, accepts only a request instant within a 30-second window and up to 1 second in
the future, and returns `INVALID` otherwise. No production class, Themis rule or Test Plan expectation was changed or
weakened. No retained Candidate 003 evidence before this run shows this class completing; this is the first retained
PASS.

## 3. Updated source correspondence (intermediate checkpoint final-6)

The final-5 patch, manifest and evidence are preserved unchanged as an intermediate Candidate 003 checkpoint.

| Artefact | SHA-256 |
| --- | --- |
| `bl-0013-candidate-003-source-final-6.patch` (69 source files against `137d7916`, 4,091 insertions, 1,340 deletions) | `780401e92b41903feb6e2b61023283d58104710a579e035f50e1695070e4c13e` |
| `bl-0013-candidate-003-source-final-6-manifest.sha256` (69 sources + patch; 70/70 OK) | `4441f31fd66006d8707a26465ea6849f9ec9849378b87ec61c2e9bbb7ad8e0d5` |
| `bl-0013-candidate-003-final-6-test-evidence.sha256` (7/7 OK) | `bb990bdf8b04a932d61be987d342f26bc64700dfe6eb6d8de339befc9630416a` |

- `git apply --reverse --check` on the final-6 patch: PASS.
- Compared with final-5, the only content difference is `HostLocalThemisAuthorisationLiveIT.java` (+25/−2); other
  `--numstat` differences are path ordering only.
- Unlike the final-5 manifest, the final-6 patch excludes the evidence patch file itself.
- Because the change is test-only, the final-5 solution-wide regression (911 tests, 121 classes, PASS) remains
  applicable to all production bytes. It was **not** re-run against final-6, and that run is bound to final-5, not
  to final-6.

## 4. Completion-gate status — explicit outstanding obligations

The following mandatory obligations are **NOT satisfied**. None is presented as passed or deferred.

| Obligation | Status | Classification |
| --- | --- | --- |
| F1 cause-specific audit recovery: correspondence of failure, scope, control decision at observation start, outcome and recovery decision; shared-domain qualification | Partial (decision-epoch and time binding only) | **Incomplete implementation** |
| F2 sustained halt / distributed clearance across CentralEngine and Agent restart, late join, missed clear and rejoin | Partial (fresh confirmation frames; the coordinator's pending-clear handling is unverified in distributed runs) | **Incomplete implementation and verification** |
| F3 production binding of Themis Central essential operations to Kybernetes host permission | Not implemented | **Incomplete implementation** |
| F4 Java/Python decision ordering, including full incarnation/endpoint binding | Partial | **Incomplete implementation** |
| F5 supersession and coherent multi-peer startup | Not demonstrated | **Incomplete implementation and verification** |
| F6 registration continuity after complete control-plane outage | Not demonstrated | **Incomplete implementation and verification** |
| F7 PostgreSQL pair-loss qualification | Partial (SQLState-08 qualification, writer-use freshness); promotion/partition/restart writer exclusivity not demonstrated | **Incomplete verification** |
| F8 functional supervision/AC-7 for every required capability | Partial (Echo sync/async/persistence live) | **Incomplete implementation** |
| F9 standalone Themis→Kybernetes signal delivery; native Java CP-Mesh capabilities | Not implemented | **Incomplete implementation** |
| F10 Echo Logging integration across all operational paths; least-privilege demonstration | Partial | **Incomplete implementation** |
| F11 exact candidate correspondence | Satisfied for the final-6 checkpoint only | — |
| §6.2 distributed fault and recovery campaign | Not executed | **Incomplete verification** (depends on F2/F5/F6/F7/F9) |
| `THEMIS-RECOV-0004`, `LOGGING-SYSTEM-0002` | Not executed | **Incomplete verification** |
| AC-1–AC-15 full traceability | Not complete | Follows the items above |

**Environmental limitations.** None identified that prevent the outstanding verification. Docker, Testcontainers,
PostgreSQL, Keycloak and multi-process JVM execution all run successfully in this environment. The only verification
limitation observed, the 600-second solution-wide `verify` bound, is resolved through bounded module-scoped
executions. Every unsatisfied item above is therefore **incomplete engineering work, not an environmental blocker**,
and is not presented as requiring Solution Architect disposition.

## 5. Documentation and constraints

- No production behaviour changed in this continuation. The new test facts source has Javadoc describing its
  fail-closed rationale.
- `kybernetes/README.md` remains as in final-5. Correcting it for the unimplemented F3/F9 capabilities is pending
  with that implementation.
- Preserved: architecture 1.1.42; BL-0013; Test Plan 000.003; DR-1–DR-8; the pending HCRL (not modified in this
  continuation); all previous candidate patches, reports and evidence; the Git index; and the staged and unstaged
  DesignNotes.
