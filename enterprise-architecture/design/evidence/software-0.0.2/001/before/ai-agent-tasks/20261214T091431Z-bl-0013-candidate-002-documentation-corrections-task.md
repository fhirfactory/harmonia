Task-Issued-At: 2026-12-14T09:14:31.916Z

Task timestamp source: `~/.junie/sessions/index.jsonl`, session `session-261214-201428-cbhv`, `lastPromptAt` epoch milliseconds `1797239671916`. The UTC filename prefix is derived from that same event.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Junie Task Detail — BL-0013 Candidate 002 documentation corrections

**Issuer** · Solution Architect, as stated in the operative assignment preserved below.  
**Repository / branch** · `fhirfactory/harmonia`, `feature/BL-0013-kybernetes-control-plane-initial-implementation`.  
**Target** · `software-0.0.2/001`; pending software HCRL `hcrl-software-0.0.2-001.pending.md`.  
**Architecture baseline** · `1.1.42`; accepted DR-1 through DR-8 remain unchanged.  
**Candidate** · BL-0013 Candidate 002, unaccepted; the documentation checkpoint remains open and the development hold remains effective.  
**Finding authority** · [Codex consolidated independent assessment](../../after/ai-agent-reports/20261214T090718Z-bl-0013-candidate-002-combined-review.md), especially I1–I5 and D1–D5. Use its actual findings; do not infer intended behavior from existing implementation.  
**Prior documentation record** · [20261214T080553Z report](../../after/ai-agent-reports/20261214T080553Z-bl-0013-documentation-report.md), whose `1,444` reactor-test claim must be reconciled or explicitly qualified without modifying the original report or retained logs.  
**Work specification** · BL-0013 revision `000.004`; it remains a candidate and is not accepted by this Task.  
**Applicable guidance** · `AGENTS.md`, the Harmonia Implementation Guide, Software Development Praxis, Architecture Review Praxis and Architecture Change Provenance.

## Authorised work

Correct the five material documentation-accuracy findings in the independent review. Documentation must state current implementation behavior, defects, incomplete paths and unverified outcomes, not intended future behavior. Preserve the accepted ownership boundaries: Kybernetes owns operational status and recovery; Themis owns security; Kleio owns AuditEvent capture and durable audit; Echo owns Logging.

Permitted changes are limited to the affected Kybernetes source Javadocs, `kybernetes/README.md`, and this Task plus its corresponding Report. Address HTTP CP-Mesh producer/consumer incompatibility; distinguish Current-State, Operational-Target-State, target satisfaction, `OperationalStatus` and host processing permission; describe the actual Themis Central processing-permission scope; correct audit/recovery, SYSTEM_HALT and PostgreSQL evidence descriptions; and correct remaining material inaccuracies identified by the review. Preserve correct documentation and avoid unrelated rewriting.

## Restrictions

- Do not change executable implementation, production logic, methods, fields, constants, signatures, APIs, wire formats, producers, parsers, policies, dependencies, tests, POMs, schemas or XSDs.
- Do not add tests or fix implementation defects. Record any additional implementation discrepancy as a documentation finding only.
- Do not modify architecture, backlog, Test Plan, pending HCRL or accepted DR-1 through DR-8.
- Do not resume Candidate 002 implementation, launch Docker/PostgreSQL/Keycloak or other infrastructure, or rerun the full repository suite to reconcile a historical count.
- Preserve original evidence and timestamps. Do not stage, commit, tag, merge, push, publish or deploy. Stop after returning the corrected documentation and evidence to the Solution Architect.

## Required verification and evidence

- Compare comment-stripped Java token streams against the pre-edit source baseline; compare Java 21 compiled production classes against the baseline using the same classpath.
- Run Java 21 Javadoc with `-Xdoclint:all` on the 110 production Kybernetes sources. Do not rerun Maven tests for this documentation-only task.
- Compare non-Java baseline content; `kybernetes/README.md` is the expected existing-file content change. Verify no executable source behavior changed and governance evidence remains intact.
- Reconcile the original `1,444` claim against retained Codex review evidence and the prior Junie transcript. Report what is established, aggregation/repeated-execution evidence, missing raw reports, and any unresolved limitation. Preserve the original report and logs.
- The Report must list each of Codex's five findings and its disposition; exact changed files and sections; executable-behavior evidence; test-count reconciliation; remaining documentation limitations; and additional implementation discrepancies discovered.

## Verbatim user-issued assignment

~~~text
## Issue Task
```
# Junie Assignment — Candidate 002 Documentation Corrections

## 1. Authority and context

The Solution Architect has reviewed Codex's consolidated independent assessment of BL-0013 Candidate 002.

**The documentation checkpoint remains open, and the development hold remains in force.**

This assignment authorises a narrowly scoped correction of documentation inaccuracies identified by Codex.

**Repository:** `fhirfactory/harmonia`\
**Branch:** `feature/BL-0013-kybernetes-control-plane-initial-implementation`\
**Software increment:** `software-0.0.2`\
**Architecture baseline:** `1.1.42`\
**Candidate:** `002`

Read the complete independent review:

`enterprise-architecture/design/evidence/software-0.0.2/001/after/ai-agent-reports/20261214T090718Z-bl-0013-candidate-002-combined-review.md`

Also read the applicable requirements in `AGENTS.md`, the Implementation Guide and Software Development Praxis.

Use the actual Codex findings as the correction authority. Do not reconstruct their details from this instruction.

## 2. Objective

Correct the **five material documentation accuracy findings** identified by Codex.

The objective is accurate documentation of the current implementation, including its known defects, incomplete functionality and unverified behaviour.

**Do not correct the underlying implementation during this assignment.**

## 3. Documentation corrections

Address all five findings in the independent review.

Pay particular attention to the following areas.

### 3.1 HTTP CP-Mesh interoperability

Document the actual wire contract and the identified incompatibility:

- CentralEngine currently emits 16 state fields.
- The Agent currently accepts exactly 14.
- The mismatch can cause an integrity rejection of otherwise valid responses.

Do not describe the Java HTTP participant as interoperable until the implementation has been corrected and verified.

Do not modify the wire format, producer or parser.

### 3.2 Operational status and Synkrisis

Ensure documentation accurately distinguishes:

- Current-State.
- Operational-Target-State.
- Target satisfaction.
- Overall Harmonia operational status.
- Host processing permission.

Clearly identify the current limitations in essential-service assessment, evidence qualification and operational-status determination.

Do not describe incomplete AC-7 functionality as fully operational.

### 3.3 Restricted essential processing

Document the actual scope of the current Themis Central processing-permission mechanism.

Explicitly describe the limitation identified by Codex: the existing permission binding does not provide sufficiently differentiated operation-specific authority.

Do not claim that the current implementation enforces narrower permissions than it actually does.

Do not change the permission implementation.

### 3.4 Recovery behaviour

Document the actual recovery limitations, including:

- The six audit-related causes that cannot currently clear.
- The distinction between operational recovery and individual AuditEvent capture.
- The unwired production clearance path for database-independent SYSTEM_HALT.
- The host-side clearance deadlock identified by Codex.
- Any additional recovery discrepancies identified in the complete review.

Preserve the accepted architectural ownership boundaries.

**Kybernetes owns operational status and recovery. Themis owns security. Kleio owns audit. Echo owns logging.**

Do not invent new architectural contracts or describe unimplemented recovery paths as functioning.

### 3.5 Remaining documentation findings

Identify and correct any additional material documentation inaccuracies in Codex's five findings.

Use the precise source references and governing provisions in the independent report.

Preserve correct existing documentation.

Avoid unnecessary rewriting of unrelated classes.

## 4. Test evidence reconciliation

Codex independently corroborated:

- 88 Kybernetes tests.
- 722 tests from the available reports.

Junie previously reported 1,444 passing reactor tests.

**Reconcile these figures against the retained evidence.**

Determine whether the difference arises from:

- Missing or excluded Maven reports.
- Multiple test executions.
- Aggregation or counting methodology.
- Other identifiable evidence limitations.

Do not infer success from an aggregate number alone.

If 1,444 tests cannot be substantiated, explicitly qualify the original claim.

Preserve the original reports and logs.

**Do not rerun the full repository test suite merely to reconcile the historical count.**

## 5. Development restrictions

The existing development hold remains effective.

During this assignment:

- No new functionality.
- No implementation defect corrections.
- No production logic changes.
- No refactoring.
- No API or wire-contract changes.
- No dependency changes.
- No new tests.
- No changes to architecture, backlog or Test Plan.
- No alteration of accepted DR-1 through DR-8.
- No resumption of Candidate 002 implementation.

Changes are limited to documentation and mandatory governance evidence.

If additional implementation defects are discovered, record them as findings without correcting them.

## 6. Verification

Verify that all changes are documentation-only.

Provide evidence that:

1. No executable source behaviour changed.
2. Javadoc remains valid under Java 21.
3. The five documentation findings are addressed.
4. The README is consistent with the corrected source documentation.
5. Existing governance evidence remains intact.

Use static comparison and appropriate non-disruptive checks.

Do not launch Docker, PostgreSQL, Keycloak or other infrastructure.

Do not repeat expensive integration or solution-wide regression solely for documentation changes.

## 7. Governance

Follow `AGENTS.md` and the applicable Software Development and Review Praxis.

Create the required Task and Report records under `software-0.0.2/001`.

The Report must include:

- Each of Codex's five findings and its documentation disposition.
- Exact files and documentation sections changed.
- Evidence that executable behaviour is unchanged.
- Reconciliation of the reported 1,444 tests against available evidence.
- Any unresolved documentation limitations.
- Any additional implementation discrepancies discovered.

Preserve original evidence and unresolved historical timestamps.

Do not modify the pending HCRL except where an existing governance requirement explicitly requires a factual documentation-progress entry; do not alter accepted decisions.

Do not stage, commit, tag, merge or push.

## 8. Completion and stopping point

Return the corrected documentation and its verification evidence to the Solution Architect.

**Stop after completing this assignment.**

Do not resume Candidate 002 implementation.

The documentation checkpoint will be independently verified by Codex before the Solution Architect considers lifting the development hold.

---

**Engineering direction:** Make the documentation accurately describe the code that exists today—not the code we intend to have tomorrow.

Preserve the implementation, preserve the evidence, and keep this correction narrowly scoped.
```
~~~

## User-provided implementation plan

~~~text
## Goal
Kybernetes Javadoc and README accurately describe current behaviour for Codex D1–D5 (incl I1–I5 limits); 1,444 reconciled; Task+Report under software-0.0.2/001; executable behaviour byte-identical.

## Scope
- in: Javadoc/comments only in listed Kybernetes sources; kybernetes/README.md; new Task + Report records.
- out: any code/test/POM/schema/HCRL/DR/backlog/test plan change; Themis/Echo sources; Maven reruns; infrastructure.

## Touch points (comments only)
- D1 agent/control/EssentialProcessingPermission class doc: proposed composition, not installed in production (Themis CentralAssembly discovers provider, deny fallback); one boolean cannot differentiate essential vs routine Themis Central management ops (repository load/read, Passport issue/renew/Role change/revoke, Role grant/withdrawal); readiness separate path; CentralOperationalGate also needs repository authority so no DB-free sustain; stale designation; NORMAL admits ESSENTIAL.
- D1/D5/I5 agent/control/HostProcessingGate: class doc (stale designation after applyAuthority/applyNoTarget/withdrawGrant; NORMAL scope admits ESSENTIAL), installGrant (rejected while halt latched -> clearance deadlock), reportIntegrityFailure (clear path unreachable from real Central under I1), latchSystemHalt/confirmSystemHalt (local epoch order only; same-epoch refresh renews receipt time; no issuance-age/sequence/restart guarantee), isEssentialDesignated return text.
- D2 agent/mesh/KybernetesHttpStateClient class doc, pollAndApply, applyState: expects exactly 14 fields; Central emits 16 (operationalStatus, essentialServices extra) -> STATE_RESPONSE_INVALID + integrity hold; recoveryVerified dropped when grant expired/rejected; local latch != Central grant fencing.
- D2/I5 agent/KybernetesAgent.pollNow doc: clear requires recoveryVerified; latched host's grant rejection yields false -> never clears; only a no-grant response preserves proof; unreachable from real Central under I1.
- D3 api/domain/OperationalStatus, SynkrisisAssessment (+ EssentialServiceAssessor.overallStatus sentence): control carried separately, not examined; OPERATIONAL possible during hold; NO_TARGET precedes confirmed loss.
- D4 central/control/ThemisCauseCatalogue, ThemisCauseResolutionVerifier: gap = missing Kybernetes observation/qualification of current capture function, not missing Themis/Kleio recovery declaration; identifier name historical; individual ACK semantics preserved. host/themis/ThemisIntegrityRestorationEvidence: timed Satellite participation only, not sufficient alone under DR-8.3.
- D5 api/domain/ControlDirective (record+constructor doc: range/syntax only, not monotonic), central/halt/PostgresMemberProbe (acquisition bound from supplied DataSource; connection failure -> unreachable/UNKNOWN accepted by qualifiedUnavailable, can contribute to pair loss).
- README: Recovery table/“missing contract” (D4), agent latch para, Essential processing (D1), state reads/JGroups (D2), status para + new concept table (Current-State, Target, target satisfaction, OperationalStatus, host permission) and status/assessment limitations (D3/I3), PostgreSQL probe para (D5), Echo/Themis/Kleio para, startup/recovery bullets (I5.3/4/5), Known gaps additions.

## Approach
Baseline copy already in $JUNIE_TMPDIR/baseline (144 files, captured 09:15:02Z; tree matches Codex fingerprint 6577bd18 with LC_ALL=C). Edit comments only; preserve correct text.

## Tests / verification
- Comment-stripped Java token comparison vs baseline (all 136 files).
- javac --release 21 -g:none -proc:none with retained classpath (/tmp/junie-session-261214-182821-tjt4/maven-classpath.txt) baseline vs current; class bytes identical.
- javadoc --release 21 -Xdoclint:all over 110 production sources.
- Non-Java byte comparison (only README differs); governance evidence files unchanged (git status/hash).
- No Maven rerun.

## Test reconciliation (established)
- Prior session transcript: reactor run finished 2026-12-14T19:01:09+11:00 (08:01:09Z) reported module totals 433+7+88+33+61+12+10+7+26+45=722; earlier identical run 18:50:54+11:00 also 722. Script summed every "Tests run:...Failures:" line (per-class + per-module summary) => 1,444 double count. Qualify claim: 722 per run; 1,444 unsubstantiated as distinct tests.

## Created artifacts
- $JUNIE_TMPDIR/baseline — transient comparison baseline (not evidence).
- To create: before/ai-agent-tasks/<UTC>-bl-0013-candidate-002-documentation-corrections-task.md; after/ai-agent-reports/<UTC>-bl-0013-candidate-002-documentation-corrections-report.md.

## Corner cases & risks
- Javadoc HTML validity (escape <, &) -> doclint check.
- Do not alter enum/reason string literals (code) — documented as historical names.
- Task-Issued-At: use attributable session index lastPromptAt if convertible; else UNRESOLVED.
~~~