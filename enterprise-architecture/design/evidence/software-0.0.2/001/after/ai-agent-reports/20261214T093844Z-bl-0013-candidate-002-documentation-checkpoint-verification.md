<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0013 Candidate 002 documentation checkpoint

Report-Produced-At: 2026-12-14T09:38:44.930637Z (UTC system clock at completed Report emission by Codex)

**REQUEST DOCUMENTATION CHANGES** · Retain the documentation hold pending two wording corrections. The known implementation gaps do not decide this checkpoint. Software acceptance and release of the hold remain with the Solution Architect.

[Task](../../before/ai-agent-tasks/unresolved-bl-0013-candidate-002-documentation-checkpoint-verification.md) · [Original findings, lines 103–122](20261214T090718Z-bl-0013-candidate-002-combined-review.md) · [Junie corrections](20261214T093253Z-bl-0013-candidate-002-documentation-corrections-report.md) · [Pending software-0.0.2/001](../../../../../review/software-0.0.2/hcrl-software-0.0.2-001.pending.md)

Reviewed the uncommitted worktree on `feature/BL-0013-kybernetes-control-plane-initial-implementation` at `a8a4436a83f05727d61859a57ed8a4223dc03f69`. Applied AGENTS.md, common governance and provenance, Review Praxis §§1/5, Software Development Praxis §§5–7 and Implementation Guide §§3–4, 7.5 and 11 to BL-0013 000.004, Plan 000.003 AC-12 documentation only. Architecture 1.1.42 DR-1–5, software DR-2/3/7/8 and AX-07/14/15/17/18 govern.

## README and Javadoc verification

References use working-tree lines in `kybernetes/README.md` and Java class names in Kybernetes or Themis Central.

| Finding | Result | Documentation compared with implementation |
| --- | --- | --- |
| D1 · Restricted processing | **PASS** | README 170–197 and EssentialProcessingPermission 7–55 correctly qualify the unwired Boolean adapter, deny fallback, shared management gate, separate readiness and repository prerequisite. CentralAssembly 182–184, 336–338, CentralManagementEndpoint 118–203 and CentralOperationalGate 140–144 agree. HostProcessingGate 166–180, 217–231, 328–335, 584–620 confirms stale designation and NORMAL admitting ESSENTIAL. |
| D2 · HTTP CP-Mesh and recovery | **FAIL** | README 298–309 and KybernetesHttpStateClient 41–45 correctly describe the 16/14 mismatch. Comparing KybernetesHttpSupport 165–205 and KybernetesAgentMeshRoutes 199–214 with the client 272–299, 508–511 isolates `operationalStatus` and `essentialServices`. The Agent reports `STATE_RESPONSE_INVALID` and holds before applying authority. The compatible-response guidance at README 162–168 and client 286–293 still conflates poll outcomes. |
| D3 · Status and permission | **FAIL** | README 337–362, OperationalStatus 5–8 and SynkrisisAssessment 9–28 correctly distinguish observations, target, satisfaction, overall status and permission. SynkrisisReconciler 59–80 carries control separately. OPERATIONAL can coexist with HOLD_GLOBAL and PermissionAuthority 98–110 restricts grants independently. EssentialServiceAssessor 44–46, 143–146 overstates when evidence yields INDETERMINATE. |
| D4 · Audit recovery | **PASS** | README 94–160, 412–419 and ThemisCauseCatalogue 25–57 agree with ThemisCauseResolutionVerifier 84–112. All six causes lack qualified Kybernetes capture-function evidence. Timed Satellite participation alone cannot resolve them (ThemisIntegrityRestorationEvidence 12–36, 95–118). MandatoryAuditCapture 13–19 concerns one occurrence. The distinct consequences match PassportService 225–230, 276–304, IdentityRoleAssignmentService 182–194 and PolicyRepositoryManagementService 108–125. Kleio retains audit authority. |
| D5 · Directives and probes | **PASS** | README 392–401, 459–463, ControlDirective 12–59 and HostProcessingGate 450–477 match SystemHaltLatch 44–53, 78–83. Same-epoch receipt renews confirmation without proving issuance freshness or restart protection. PostgresMemberProbe 63–105 sets SQL timeouts after acquisition. Unreachable UNKNOWN can count toward pair loss under DatabaseMemberEvidence 74–76 and PairLossQualifier 43–90. |

**Independent SYSTEM_HALT coverage passes.** README 86–92, 132–146 and 444–458 correctly separate publication from receipt and local denial from Central issuance. The independent clear has only test callers. Writer recovery invokes the JDBC monitor, whose verifier rejects an active independent halt. See DatabaseIndependentHaltCoordinator 102–181, KybernetesCentralEngine 346–372, CompositeRecoveryVerifier 115–117 and KybernetesAgentMeshRoutes 199–213.

## Minimum corrections

Bounded in-memory Java 21 calls used the verified classes, a fixed clock and synthetic inputs. No HTTP exchange or infrastructure was involved.

1. **D2** · Amend README 162–168 and KybernetesHttpStateClient 286–293. With a compatible 14-field input reporting recovery, expiry returns `NO_GRANT / GRANT_EXPIRED`, host rejection returns `UNVERIFIED / GRANT_REJECTED_BY_HOST`. Both results retain `authoritative=true` and clear `recoveryVerified`. Limit “only a response with no grant” to an active SYSTEM_HALT latch. With only an integrity hold, successful installation can preserve proof. Clearing integrity discards that grant and triggers another poll. See client 343–350, 382–391, AgentStatePollResult 20–41, HostProcessingGate 302–318, 419–425 and KybernetesAgent 261–274.
2. **D3** · In EssentialServiceAssessor 44–46, limit the single-observer statement to all-unavailable reports. One consistent observer covering two members yielded INDETERMINATE, DEGRADED and AVAILABLE for zero, one and two functional members respectively (91–130). At 143–146 state the precedence after NO_TARGET and input validation. Current required-service loss yields DOWN even with another required service missing or stale. Missing evidence alone yielded INDETERMINATE (159–181). These distinctions change the status a reader should expect.

## Historical Maven evidence

**PASS · 722 executions per selected reactor run, including 88 Kybernetes, zero failures, errors or skips.** Independently summed both successful Java 21 runs in `~/.junie/sessions/session-261214-182821-tjt4/transcript.md` lines 10838–11405 and 14486–15053. Each has 87 class rows and ten module totals (433, 7, 88, 33, 61, 12, 10, 7, 26, 45). The script at 15065–15167 added both levels of one run, producing 1,444. Two runs also sum to 1,444 executions, without demonstrating extra coverage.

The 87 Surefire XMLs grouped at 08:00–08:01 UTC on 14 December match both class/count lists. Only one matching XML set remains. The transcript establishes repetition. XML names repeat, so 722 measures executions per run. No Maven rerun or solution-wide inference.

## Change integrity and resulting state

- **PASS** · Verified all 144 hashes in `/tmp/junie-session-261214-201428-cbhv/baseline/manifest.sha256`. Removing Javadoc blocks gave identical bytes for 136 Java pairs (110 production, 26 test). Only Junie's listed 12 production files and README changed. Substituting the baseline into the 156-path implementation manifest reproduced the original review digest `6577bd184c96de6132231ab05fc6d23a72709c1a2778eeee723291f3f5e27881`.
- **PASS** · Junie's two class trees matched. Independent in-memory JDK 21.0.13.1 compilation of current production with the retained classpath and `--release 21 -g:none -proc:none -Xdoclint:all/protected` matched all 154 baseline classes. Junie's session `261214-201428-cbhv` transcript lines 2742–2759 records Javadoc exit 0 for 110 sources. Inspected generated Java 21 HTML and corroborated both implicit-constructor warnings (EssentialServiceAssessor and PairLossQualifier). HTML generation was not repeated. Session files are transient.
- **PASS within observed scope** · The prior review, earlier documentation report and pending HCRL match Junie's three hashes. Candidate 001 patch matches its sidecar. All 43 pre-existing iteration evidence and review files and the 156-path implementation manifest remained unchanged during verification. Current digest from `git ls-files -mo --exclude-standard -- kybernetes echo themis pom.xml | sort | xargs sha256sum | sha256sum` `d62e896d738578ead3a91fcc69119589f84162a6bf44165c564c1fbf3f459a2c`. Earlier preservation claims extend only to the available comparisons.

Only this Report and the linked Task added, unstaged. HEAD, index, pending HCRL and DR-1–8 preserved. Task entry time and prefix remain **UNRESOLVED** for Solution Architect treatment before closure. Historical qualifications unchanged. No implementation resumed or software disposition made.
