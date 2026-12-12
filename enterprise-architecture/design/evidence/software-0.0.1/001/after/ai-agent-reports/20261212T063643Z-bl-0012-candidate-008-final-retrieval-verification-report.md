Report-Produced-At: 2026-12-12T06:36:43.991209Z

Event source: architecture_review_evidence.emit_record system UTC clock immediately after completed initial Report emission; field/filename synchronization is provenance maintenance.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0012 Candidate 008 final Retrieval verification

**Recommendation · Confirm qualified implementation acceptance for the exact Candidate 008 once the remaining qualifications are explicitly dispositioned.** The focused Retrieval component gate passed. The updated evidence supports 15 PASS, 139 UNRESOLVED and two DEFERRED across Test Plan 000.006. Two component vectors are promoted to PASS. Four mixed privacy vectors now have a demonstrated component portion, with their required live results still UNRESOLVED. Candidate 008 remains unaccepted and the software HCRL remains pending. [Task][task] · [Pending proposal][hcrl] · [Additive Test Plan disposition][matrix]

## Exact implementation and execution

Assessment used accepted Architecture 1.1.41, BL-0012 revision 000.006, Test Plan 000.006 and the previously reviewed Candidate 008. The disposable Maven tree was extracted from HEAD `81ff1866ab3dc29bf02b6a5332b4c321806cacc2`, tree `355f8e66b720eddd1e5341fc65397ccc2fc907f4`. The Candidate 007 and Candidate 008 patches were replayed in order for their Echo paths. Both submitted patch checksums verified. Candidate 008's SHA-256 is `5ec1d278078a6e8c3a13608df4b087971bd232131662e2a8641f7337685af8b9`. All 14 candidate Echo paths matched the governing result hashes in the reconstruction and the working tree. Test Plan SHA-256 remains `e385959bc3c8a23f798d6a8dffb835c062231a48dd78bcc9b59c1df157c8c3bf`. The earlier 156-row reconciliation retains its original 13/141/2 results. [Accepted Architecture][arch] · [Candidate patch][patch] · [Plan][plan] · [Prior matrix][baseline]

The new JUnit fixture was placed only in the disposable Echo Central test tree. It reused the existing query test JDBC fixture and test policy content from the live Retrieval support. The real HTTP handler, `LogEventQueryService`, `ThemisOperationGate`, signed policy/Passport verification and real Satellite local authoriser ran in-process. A controlled `HttpExchange` exercised the actual handler's ordered authorization, query and serialization path. A local socket capability check returned `Operation not permitted`, so the handler fixture required no listener. The JDBC result set, Central Passport issuance and selected-Role mismatch input were controlled. The Satellite negative used a genuinely unverifiable synthetic signed replacement after a verified heartbeat required its revision. The test positively detected both the failed snapshot activation and the absence of active authority. No database, Keycloak or Grafana was started. [Retained test fixture][fixture] · [Maven transcript][execution]

With OpenJDK 21.0.13.1 and Maven 3.9.12, from the reconstructed root:

```bash
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
timeout 240s mvn -o -B -pl echo/echo-central -am test-compile
timeout 180s mvn -o -B -pl echo/echo-central -am \
  -Dtest=Candidate008RetrievalEvidenceTest -Dsurefire.failIfNoSpecifiedTests=false test
```

The first command compiled the reactor and executed no tests. The second selected only the new suite. It exited zero in 4.827 s. Surefire named 10 cases, all passed, with zero failures, errors or skips. No timeout or stall occurred. To reproduce it, copy the [retained fixture][fixture] to the reconstructed Echo Central retrieval test package as `Candidate008RetrievalEvidenceTest.java` before running the second command. The accepted full Maven and PostgreSQL suites were not rerun. [Execution transcript][execution]

| Executed case | Observed result |
| --- | --- |
| `authorisesCleanSignedEventAtTheSameHandler` | Valid signed Passport and scope, one consumed signed row, `200` and verified provenance. |
| `distinguishesActualAuthorisedEmptySelectionFromDisclosureDenial` | One JDBC selection without any result row, `200 {"events":[]}`. |
| `consumesOutOfScopeRowAndAbortsAuthorisedResponse` | Otherwise authorised query opened JDBC and consumed a foreign-origin row. Fixed `500 SAFE_RESPONSE_VALIDATION_FAILED` with no events. |
| `rejectsContaminatedRawFieldWithoutEchoingIt` | Consumed in-scope row with a prohibited operation marker. Fixed validation failure and no marker exposure. |
| `rejectsProhibitedOpaqueIdentifierWithoutEchoingIt` | Consumed in-scope row with an unsafe synthetic identifier. Fixed validation failure and no identifier exposure. |
| `forcedTypedValidationFailureCannotReleaseAuthorisedResponse` | One verified call to the forced rejecting typed validator; fixed validation failure and no events. |
| `validLegacySignatureDoesNotExposeOperationalCorrelation` | Valid format-2 legacy signature, `200`, verified provenance and no legacy correlation field or value. |
| `actualThemisDenialNeverAccessesTheSeededRepository` | Real Satellite rejected the otherwise eligible but unscoped Role, `403 OPERATOR_NOT_AUTHORISED` and zero JDBC connections, selections and rows. The contaminated fixture was available. |
| `unverifiableRequiredReplacementWithholdsRepositoryAccess` | Working authorised control before the valid heartbeat required revision 2. The tampered replacement signature failed verification, leaving authority unavailable. `503 THEMIS_AUTHORITY_UNAVAILABLE` and zero JDBC connections, selections and rows with the contaminated fixture available. |
| `mismatchedSelectedRoleFromScopeProviderWithholdsRepositoryAccess` | A controlled scoped-authoriser seam supplied a permit with a mismatched selected Role. The real Echo gate returned `503 THEMIS_AUTHORITY_UNAVAILABLE` and made zero JDBC accesses. |

The fixture checked its response bodies and headers and captured standard output/error for deliberately prohibited data markers, including the raw field, opaque identifier, legacy correlation and bearer fixture token. The HTTP exchange verification exercises the application's response boundary directly. Independent deployment diagnostics, on-wire transport and browser output remain outside this component result. [Fixture][fixture] · [Additive mapping][matrix]

## Updated component disposition

- `LOGGING-AUTH-0003.03` **PASS** at the prescribed component boundary. Combine the retained same-snapshot permit/scope result during forced replacement with the new real-Satellite unverifiable replacement and Echo Role mismatch, both withholding repository access. A `RoleRetrievalScope` carries no independent revision metadata. The verified single-snapshot Themis binding and supported mismatch/unavailability checks are the basis of this result. The live signed scope activation cases `.04/.06` remain open. [Prior disposition][prior] · [Updated mapping][matrix]
- `LOGGING-AUTH-0003.05` **PASS**. The valid request consumed the injected out-of-scope JDBC row and emitted only the fixed validation response. The empty control used the actual query path and returned a distinct success response. [Updated mapping][matrix]
- `LOGGING-PRIVACY-0003.01–.04` **component PASS** for contaminated input, scoped denial and unavailable authority with the contaminated fixture present, and forced typed rejection with the clean control. The mixed rows and parent remain UNRESOLVED until actual governed API, committed test records, browser and diagnostic evidence close the live observations. [Updated mapping][matrix]

No new production software issue arose in the tested scope. The previous proposal's focused PEP check is satisfied. Candidate 008 still requires exact-result confirmation and explicit disposition of the residual required verification under Software Development Praxis §§6–8. [Software Development Praxis][praxis]

## Proposed qualifications, owners and due points

For every open item below, later execution requires an attributable assignment and approved environment or artefact access. The role named here is accountable under existing authority. The actual future executor and environment remain unassigned where the record supplies neither. [Prior risk/qualification matrix][prior] · [Pending verification dispositions][hcrl-verify]

| Open evidence and risk accepted if carried | Responsible role and required evidence | Due point and restriction |
| --- | --- | --- |
| Isolated WARN/ERROR transport, console, timeout and invalid or unrelated ACK barriers remain open. Premature completion and unconfirmed work may escape detection. | Echo Log-Satellite and participating application integration. Observe each controlled pending/release timeline and matching ACK. | Next approved delivery verification, before reliance on synchronous application acceptance. |
| TRACE bounded admission, pressure and correlation remain open. TRACE work or capacity accounting could differ from the verified INFO/DEBUG controls. | Echo Log-Satellite. Observe TRACE admission, pending identity, blocked producer, exact ACK and returned capacity. | Next approved delivery verification, before operational TRACE receipt/pressure claims. |
| Central acceptance is still not correlated to three controlled rollback/uncertainty/replay vectors. Ownership transfer or durable outcome attribution could be wrong under failure. | Echo.Central with Log-Persistence as controlled transaction witness. Correlate actual acceptance, original and subsequent attempts, pending state and no false commit/loss claims for `LOGGING-STORE-0007.01/.03/.04`. | Next approved Central verification, before operational responsibility/replay reliance. |
| Authentic old policy bytes and signed-consumer compatibility are unproved. Reusing a retained revision could fail signature or activation checks. | **Themis policy authority**. Establish authorised custody and access to an attributable predecessor revision, digest and signature. Compare canonical round-trip bytes and run existing consumers' verification. | Before first prior-revision reuse or compatibility claim. If unavailable, obtain explicit disposition. |
| Outstanding source/admission and adverse lifecycle privacy observations remain open. Unchecked input or diagnostic fallback may go undetected outside covered controls. | Echo and participating source application integration. Witness the remaining source-field markers and adverse fail-closed checks with safe controls. Echo owns Retrieval enforcement and the still-open live Retrieval privacy work. | At the first approved source/lifecycle and governed integration setup, before use beyond synthetic assurance or an operational zero-PHI claim. |
| Live delivery, HA, secure transport, actual Themis/Grafana binding, deployed zero-PHI and end-to-end reproducibility remain incomplete. | Echo, Themis policy authority, Log-Persistence, participating applications and approved infrastructure roles at each existing boundary. Verify with actual secured multi-host nodes, supported HA, independent durable reads, real scoped authority and OAuth/TLS browser evidence. | Before the corresponding operational reliance, release assurance or deployment authorisation. The focused component result does not satisfy those claims. |
| `LOGGING-SYSTEM-0001` remains unresolved. End-to-end behaviour through real governed ingress and egress is unobserved. | **Harmonia system integration/assurance activity**, with the responsible workflow and Echo participants. Choose a representative governed path, executor and environment, then correlate ingress/processing/egress with accepted log, committed state and authorised view. | When the governed path is available, before asserting System assurance or authorising deployment relying on that path. |
| Two System deferrals and Themis logging adoption remain deferred. | Kybernetes `software-0.0.2` and Kleio `software-0.0.3` retain their respective System cases. Themis adopting Echo as its own logger retains the agreed deferral. | Existing owning increments for the System cases. Future Themis logger work requires its own authorised assignment. |
| Production DR-3B/DR-9 gates remain separate. | Echo.Central retains loss determination/reporting. Establish the authoritative production loss witness, source, coverage and runtime binding. Authorised database-owner, restore-baseline and key-custody roles must establish actual cutover, rollback, restoration, historical-key selection and compromise treatment. | Before production confirmed-loss reliance, the relevant database operations or production historical-key reliance. |
| Temporal and inherited evidence deficiencies remain open. | Solution Architect dispositions govern unresolved issuance times and filename prefixes and the earlier documented metadata, layout and reference findings. | Before HCRL closure. Preserve all recorded values. |

## Final wording submitted for confirmation

> Accept with the recorded qualifications the exact Candidate 008 implementation of BL-0012 revision 000.006 under Architecture 1.1.41 and the verified Candidate 007/008 patch chain. Credit the already accepted retained evidence and ten newly passed Retrieval component cases. Adopt the additive Test Plan disposition of 15 PASS, 139 UNRESOLVED and two DEFERRED. Confirm the listed component exceptions, live/System carry-forward restrictions, accountable roles and due points. Acceptance is scoped to the restricted implementation baseline. Production deployment, database cutover/restoration, historical signing-key controls and authoritative production-loss evidence require their separate permissions and verification. Preserve the agreed Themis logger adoption deferral and inherited evidence qualifications.

The pending HCRL now records the verification facts and proposal. The only repository changes from this activity are the pending record and the new evidence files in iteration 001. The Java fixture ran outside the worktree. The original patch, Plan, reconciliation and implementation bytes remain intact. No registration, software acceptance, release allocation, deployment, staging, commit, merge, tag or push took place. [Final pending wording][hcrl] · [Verification task][task]

[task]: ../../before/ai-agent-tasks/unresolved-bl-0012-candidate-008-final-retrieval-verification-task.md
[hcrl]: ../../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md#candidate-008-final-acceptance-for-confirmation
[hcrl-verify]: ../../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md#candidate-008-final-retrieval-verification
[matrix]: ../bl-0012-candidate-008-final-retrieval-disposition.tsv
[baseline]: ../bl-0012-candidate-008-independent-test-plan-000006.tsv
[fixture]: ../bl-0012-candidate-008-final-retrieval-probe.java.txt
[execution]: ../bl-0012-candidate-008-final-retrieval-maven.txt
[patch]: ../UNRESOLVED-bl-0012-echo-candidate-008.patch
[plan]: ../../../../../../testing/plans/logging-test-plan.md
[arch]: ../../../../../register/1.1.41/hcrl-1.1.41-001.complete.md
[praxis]: ../../../../../../governance/software-development-praxis.md#6-solution-wide-candidate-submission-and-evidence
[prior]: 20261212T063256Z-bl-0012-candidate-008-final-component-verification-disposition-report.md
