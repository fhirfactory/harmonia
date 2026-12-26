<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0016 Increment 2A Calliope Test Report

## Candidate and scope

This report covers the issued [BL-0016 Increment 2A Task](../before/ai-agent-tasks/unresolved-junie-bl-0016-2a.md), [Design Note 000.003](../../../../../implementation/bl-0016-increment-2-design-note.v000.003.md), and [Calliope Test Plan 000.003](../../../../../testing/plans/calliope-test-plan.v000.003.md). The exact base, candidate file hashes and local JAR hash are in the [candidate source inventory](calliope-increment-2a-candidate-inventory.md). The implementation is limited to the approved Calliope packages; no Increment 1 source, native/core model, `Topic`, identifier, POM, consumer or architecture release source was changed.

## Active Increment 2A vector results

All 45 active Increment 2A vectors have a JUnit `@DisplayName` equal to the specified vector ID. The final Calliope package run executed all 584 module tests: **584 passed, 0 failed, 0 errored, 0 skipped**. The 45 vector results below are included in that count; the retired `CALLIOPE-HB-0001.02` was not run or rebound.

| Vector | Executable locator | Result |
| --- | --- | --- |
| `CALLIOPE-PR-0001.01` | `ProtectedResourceContractTest.calliopePR0001_01_readObservesWithoutChangingTheResource` | PASS |
| `CALLIOPE-PR-0001.02` | `ProtectedResourceContractTest.calliopePR0001_02_readCanReturnADeeplyImmutableSnapshot` | PASS |
| `CALLIOPE-PR-0002.01` | `ProtectedResourceContractTest.calliopePR0002_01_updateAndReplacementUseExclusiveAccess` | PASS |
| `CALLIOPE-PR-0003.01` | `ProtectedResourceConcurrencyTest.calliopePR0003_01_serializesFiveHundredCompoundUpdatesPerWorker` | PASS |
| `CALLIOPE-PR-0004.01` | `ProtectedResourceConcurrencyTest.calliopePR0004_01_readerCannotObserveHalfOfAnUpdate` | PASS |
| `CALLIOPE-PR-0005.01` | `ProtectedResourceContractTest.calliopePR0005_01_defaultAcquisitionBudgetIsOneSecond` | PASS |
| `CALLIOPE-PR-0005.02` | `ProtectedResourceContractTest.calliopePR0005_02_constructorCanSetItsDefaultBudget` | PASS |
| `CALLIOPE-PR-0006.01` | `ProtectedResourceContractTest.calliopePR0006_01_explicitBudgetDoesNotReplaceTheDefault` | PASS |
| `CALLIOPE-PR-0006.02` | `ProtectedResourceContractTest.calliopePR0006_02_explicitBudgetCanWaitWithAZeroDefault` | PASS |
| `CALLIOPE-PR-0007.01` | `ProtectedResourceContractTest.calliopePR0007_01_updateExceptionPropagatesAndUnlocksForAnotherWorker` | PASS |
| `CALLIOPE-PR-0007.02` | `ProtectedResourceContractTest.calliopePR0007_02_readExceptionPropagatesAndUnlocksForAnotherWorker` | PASS |
| `CALLIOPE-PR-0008.01` | `ProtectedResourceConcurrencyTest.calliopePR0008_01_interruptionExitsQueuedUpdateWithoutCallingIt` | PASS |
| `CALLIOPE-PR-0009.01` | `ProtectedResourceConcurrencyTest.calliopePR0009_01_appendAndExchangeHaveOneLinearizedOutcome` | PASS |
| `CALLIOPE-PR-0009.02` | `ProtectedResourceContractTest.calliopePR0009_02_exchangeRejectsIdentityAndTransfersDisjointOwnership` | PASS |
| `CALLIOPE-PR-0010.01` | `ProtectedResourceConcurrencyTest.calliopePR0010_01_distinctResourcesProgressIndependently` | PASS |
| `CALLIOPE-PR-0011.01` | `ProtectedResourceContractTest.calliopePR0011_01_aliasesReferToTheSameStableWrapper` | PASS |
| `CALLIOPE-PR-0012.01` | `ProtectedResourceContractTest.calliopePR0012_01_allFourOperationsTimeOutWithoutCallbackOrExchange` | PASS |
| `CALLIOPE-PR-0013.01` | `ProtectedResourceConcurrencyTest.calliopePR0013_01_detachedValueCanBeProcessedAfterExchange` | PASS |
| `CALLIOPE-PR-0014.01` | `ProtectedResourceContractTest.calliopePR0014_01_negativeConstructorBudgetIsRejected` | PASS |
| `CALLIOPE-PR-0014.02` | `ProtectedResourceContractTest.calliopePR0014_02_negativePerCallBudgetsAreRejectedBeforeMutation` | PASS |
| `CALLIOPE-PR-0014.03` | `ProtectedResourceContractTest.calliopePR0014_03_nullArgumentsAreRejectedBeforeWaitingOrMutation` | PASS |
| `CALLIOPE-PR-0014.04` | `ProtectedResourceContractTest.calliopePR0014_04_longPositiveBudgetDoesNotOverflow` | PASS |
| `CALLIOPE-PR-0015.01` | `ProtectedResourceContractTest.calliopePR0015_01_zeroDefaultSucceedsWhenLockIsFree` | PASS |
| `CALLIOPE-PR-0015.02` | `ProtectedResourceContractTest.calliopePR0015_02_zeroOverrideIsImmediateWhenLockIsHeld` | PASS |
| `CALLIOPE-PR-0015.03` | `ProtectedResourceContractTest.calliopePR0015_03_positiveSubMillisecondBudgetRetainsNanoseconds` | PASS |
| `CALLIOPE-PR-0015.04` | `ProtectedResourceContractTest.calliopePR0015_04_zeroAttemptHonorsAnExistingInterrupt` | PASS |
| `CALLIOPE-OS-0001.01` | `OperationalStateTest.calliopeOS0001_01_statusVocabularyAndValuesAreExact` | PASS |
| `CALLIOPE-OS-0002.01` | `OperationalStateTest.calliopeOS0002_01_recordEqualityHashAndTupleAreValueBased` | PASS |
| `CALLIOPE-OS-0003.01` | `OperationalStateTest.calliopeOS0003_01_bothConstructorsRejectMissingStatus` | PASS |
| `CALLIOPE-OS-0004.01` | `OperationalStateTest.calliopeOS0004_01_optionalStringsRemainIndependent` | PASS |
| `CALLIOPE-CO-0001.01` | `ConfigurationObjectTest.calliopeCO0001_01_baseInstancesAreIndependentAndHaveNoRequiredFields` | PASS |
| `CALLIOPE-CO-0002.01` | `ConfigurationObjectTest.calliopeCO0002_01_subtypeOwnsNestedDefensiveCopyAndImmutableExposure` | PASS |
| `CALLIOPE-HB-0001.01` | `HeartbeatTest.calliopeHB0001_01_componentAndActivityDataStartIndependentlyUnknown` | PASS |
| `CALLIOPE-HB-0001.03` | `HeartbeatTest.calliopeHB0001_03_snapshotIsDetachedImmutableAndExcludesPayloads` | PASS |
| `CALLIOPE-HB-0001.04` | `HeartbeatTest.calliopeHB0001_04_reversedBoundsAreRejectedWithoutReplacingValidPair` | PASS |
| `CALLIOPE-HB-0001.05` | `HeartbeatTest.calliopeHB0001_05_equalPositiveBoundsAreAccepted` | PASS |
| `CALLIOPE-HB-0001.06` | `HeartbeatTest.calliopeHB0001_06_nullMinimumIsRejected` | PASS |
| `CALLIOPE-HB-0001.07` | `HeartbeatTest.calliopeHB0001_07_nullMaximumIsRejected` | PASS |
| `CALLIOPE-HB-0001.08` | `HeartbeatTest.calliopeHB0001_08_negativeMinimumIsRejected` | PASS |
| `CALLIOPE-HB-0001.09` | `HeartbeatTest.calliopeHB0001_09_zeroBoundsAreRejected` | PASS |
| `CALLIOPE-HB-0001.10` | `HeartbeatTest.calliopeHB0001_10_negativeMaximumIsRejected` | PASS |
| `CALLIOPE-HB-0001.11` | `HeartbeatTest.calliopeHB0001_11_missingTopicIsRejected` | PASS |
| `CALLIOPE-HB-0001.12` | `HeartbeatTest.calliopeHB0001_12_ownerSuppliedTopicShapesRemainOpaqueAndUnchanged` | PASS |
| `CALLIOPE-HB-0001.13` | `HeartbeatTest.calliopeHB0001_13_invalidAssessmentPreservesVerifiedTimeAndUpdatesAssessment` | PASS |
| `CALLIOPE-HB-0001.14` | `HeartbeatTest.calliopeHB0001_14_expiredAssessmentPreservesVerifiedTimeAndUpdatesAssessment` | PASS |

## Executed commands and outcomes

| Command | Scope / environment | Outcome |
| --- | --- | --- |
| `timeout --signal=TERM --kill-after=5s 110s mvn -B -ntp -pl calliope -am clean package` | Java 21.0.13.1; Maven 3.8.7; Calliope and parent; clean recompilation of production and test sources | PASS; 584 tests, no failures/errors/skips; final local JAR hash is in the candidate inventory |
| `timeout --signal=TERM --kill-after=5s 60s mvn -B -ntp -pl calliope -am dependency:tree` | Same repository and POM configuration | PASS; JUnit Jupiter test-only, no production dependency |
| `timeout --signal=TERM --kill-after=5s 45s mvn -B -ntp -pl calliope help:active-profiles` | Effective Calliope Maven profiles | PASS; no active profiles |
| `timeout --signal=TERM --kill-after=5s 110s javadoc -Xdoclint:all -Werror -quiet -d calliope/target/apidocs -classpath calliope/target/classes -sourcepath calliope/src/main/java net.fhirfactory.harmonia.frameworks.concurrent net.fhirfactory.harmonia.model.configuration net.fhirfactory.harmonia.model.operations` | Java 21; all new public APIs in the three assigned packages | PASS; no doclint warnings or errors |
| `javap -classpath calliope/target/calliope-0.1.0-SNAPSHOT.jar -public` on the eight added production types; `javap -private -c` on `ProtectedResource` | Produced Calliope JAR | PASS; eight `ProtectedResource` overloads expose both checked exceptions, private wrapper/lock state and compiled timed-lock/finally-unlock paths inspected |

An initial local run exposed one incorrect detached-list expectation in `CALLIOPE-PR-0009.02`; the expected value was corrected, then the clean suite passed. The first strict doclint attempt identified 11 missing tags; the getters and status-only constructor were documented, then strict doclint passed. Neither resolved development finding remains in the final candidate.

The post-Report clean rebuild, exact-source 584-test rerun, strict doclint and packaged API/bytecode inspection are formally recorded in the [verification addendum](ai-agent-reports/20261226T012139Z-bl-0016-increment-2a-verification-addendum.md), preserving the original Implementation Report's production timestamp.

## DR-8 gates and unresolved outcomes

Two bounded `mvn -B -ntp clean verify` full-reactor attempts timed out during development (480 seconds and 580 seconds). The longer attempt had reached module 52 of 61 (`kleio-fhir`) at timeout; a prior run showed distributed JGroups members still joining. Neither run established a final reactor result or a test failure, and both predated the last test/documentation refinements. Record both as **TIMEOUT**, not PASS/FAIL; they are not exact-final-candidate full-reactor passes. No unchanged full-reactor retry was made.

No composed runtime or Paradeigma System environment was started. K01–K11, all Kybernetes cases/vectors across CP-1–3, THEMIS-RECOV-0004, LOGGING-SYSTEM-0002 and the System-level Mechane scenarios remain unexecuted. The repository has no deployment Compose configuration selected for this assignment; applicable System gates remain open for their maintained environment and require Solution Architect disposition before acceptance. The overall integrated candidate is therefore **UNRESOLVED** despite the focused Calliope PASS. No solution-wide acceptance or release-readiness claim is made.

## Conformance and limitations

- **BL-0016 AC-6 / AC-11:** the four PR/OS/CO/HB vector groups cover the authorised 2A utility/value scope. This is not a claim that the solution-wide AC-11 candidate gate has passed.
- **Architecture review:** the additions implement the already-adjudicated DR-5 packages and 2A contracts. No material architectural change, dependency boundary, Architecture 1.1.51 reconciliation, UUID codec or migration was introduced. The implementation preserves transient operational data (AX-09), distinguishes the prior heartbeat result from pending response (AX-14), handles contention/interruption as normal failure outcomes (AX-10), records timeouts as unresolved (AX-15), and does not infer approval from successful tooling (AX-17); formal evidence follows AX-08. No Architecture release increment applies.
- **Defensive behavior:** null/negative input checks precede lock acquisition; timeout conversion saturates on overflow; checked timeout and interruption remain distinct; callback exceptions propagate while `finally` unlocks; a same-reference exchange is rejected; heartbeat bounds update atomically; secret payloads are omitted from snapshots and diagnostics.
- **Known limitation:** the full-reactor and composed System gates have not passed or received an explicit waiver. Keep this candidate pending independent verification and Solution Architect disposition; stop before Increment 2B.