<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0016 Increment 2A supplementary Calliope Test Report

## Candidate and scope

This report covers [Task 000.004](junie-bl-0016-2a.v000.004.md), Architecture `1.1.50`, BL-0016 `000.005`, Design Note `000.005`, Calliope Test Plan `000.005`, and System Test Plan `000.006`. The exact combined source and artifact identity is in the [supplementary candidate inventory](calliope-increment-2a-supplement-candidate-inventory.md). The earlier [45-vector Test Report](calliope-increment-2a-test-report.md) remains unchanged.

The final Calliope clean package executed **615 tests: 615 passed, 0 failed, 0 errored, 0 skipped**. This includes all 45 preserved vectors and all 31 supplementary vectors below. Each active vector has its exact ID as a JUnit `@DisplayName`; `CALLIOPE-ENV-0002.04` remains retired and is not rebound.

## Active Increment 2A vector dispositions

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
| `CALLIOPE-CF-0001.01` | `ConfigurationDeclarationsTest.cf0001_01_configurationFileHasOrdinaryNoArgMutableAccessors` | PASS |
| `CALLIOPE-CF-0001.02` | `ConfigurationDeclarationsTest.cf0001_02_solutionOwnerFieldsRemainIndependentAndWritable` | PASS |
| `CALLIOPE-CF-0001.03` | `ConfigurationDeclarationsTest.cf0001_03_componentDeclarationCanBePopulatedAndOwnerReplaced` | PASS |
| `CALLIOPE-CF-0002.01` | `ConfigurationDeclarationsTest.cf0002_01_allDeclarationsAreExtensibleAndInheritedFileStateIsShared` | PASS |
| `CALLIOPE-CF-0002.02` | `ConfigurationDeclarationsTest.cf0002_02_declarationHierarchyIsSeparateFromEffectiveConfigurationBase` | PASS |
| `CALLIOPE-CF-0003.01` | `ConfigurationDeclarationsTest.cf0003_01_declarationVersionChangesIndependently` | PASS |
| `CALLIOPE-CF-0003.02` | `ConfigurationDeclarationsTest.cf0003_02_checksumTextIsOpaqueAndPreservedExactly` | PASS |
| `CALLIOPE-CF-0004.01` | `ConfigurationDeclarationsTest.cf0004_01_conceptAndRoleTopicsRetainDistinctOrderedVersionedPaths` | PASS |
| `CALLIOPE-ENV-0001.01` | `HarmoniaEnvironmentPropertiesTest.env0001_01_turkishDefaultLocaleDoesNotChangeEnvironmentKeyNormalization` | PASS |
| `CALLIOPE-ENV-0001.02` | `HarmoniaEnvironmentPropertiesTest.env0001_02_eachPeriodAndHyphenBecomesAnUnderscore` | PASS |
| `CALLIOPE-ENV-0002.01` | `HarmoniaEnvironmentPropertiesTest.env0002_01_absentMandatoryValuesHaveDistinctMissingOutcomes` | PASS |
| `CALLIOPE-ENV-0002.02` | `HarmoniaEnvironmentPropertiesTest.env0002_02_absentOptionalValuesReturnExplicitTypedDefaults` | PASS |
| `CALLIOPE-ENV-0002.03` | `HarmoniaEnvironmentPropertiesTest.env0002_03_paddedStringsArePreservedForMandatoryAndOptionalReads` | PASS |
| `CALLIOPE-ENV-0002.05` | `HarmoniaEnvironmentPropertiesTest.env0002_05_emptyTypedValuesAreInvalidRatherThanMissingOrDefaulted` | PASS |
| `CALLIOPE-ENV-0002.06` | `HarmoniaEnvironmentPropertiesTest.env0002_06_presentEmptyMandatoryStringIsInvalid` | PASS |
| `CALLIOPE-ENV-0002.07` | `HarmoniaEnvironmentPropertiesTest.env0002_07_presentEmptyOptionalStringIsNotReplacedByItsDefault` | PASS |
| `CALLIOPE-ENV-0002.08` | `HarmoniaEnvironmentPropertiesTest.env0002_08_whitespaceOnlyMandatoryStringIsInvalid` | PASS |
| `CALLIOPE-ENV-0002.09` | `HarmoniaEnvironmentPropertiesTest.env0002_09_whitespaceOnlyOptionalStringIsPreservedVerbatim` | PASS |
| `CALLIOPE-ENV-0003.01` | `HarmoniaEnvironmentPropertiesTest.env0003_01_booleanParserAcceptsMixedAsciiCaseTokens` | PASS |
| `CALLIOPE-ENV-0003.02` | `HarmoniaEnvironmentPropertiesTest.env0003_02_booleanParserRejectsAliasesAndPaddingWithoutFallback` | PASS |
| `CALLIOPE-ENV-0004.01` | `HarmoniaEnvironmentPropertiesTest.env0004_01_integerParserAcceptsAsciiSignedDecimalBoundaries` | PASS |
| `CALLIOPE-ENV-0004.02` | `HarmoniaEnvironmentPropertiesTest.env0004_02_integerParserRejectsOverflowRatherThanWrapping` | PASS |
| `CALLIOPE-ENV-0004.03` | `HarmoniaEnvironmentPropertiesTest.env0004_03_integerParserRejectsFractionsHexSignsAndPadding` | PASS |
| `CALLIOPE-ENV-0005.01` | `HarmoniaEnvironmentPropertiesTest.env0005_01_enumNamesUseTheRequestedClassNotConstantRendering` | PASS |
| `CALLIOPE-ENV-0005.02` | `HarmoniaEnvironmentPropertiesTest.env0005_02_enumParserRejectsUnknownCasePaddingAndOrdinalTokens` | PASS |
| `CALLIOPE-ENV-0005.03` | `HarmoniaEnvironmentPropertiesTest.env0005_03_enumConsumerIsTypeSafeAtCompileTime` | PASS |
| `CALLIOPE-ENV-0006.01` | `HarmoniaEnvironmentPropertiesTest.env0006_01_successfulValuesAndDefaultsNeverReachCapturedProcessStreams` | PASS |
| `CALLIOPE-ENV-0006.02` | `HarmoniaEnvironmentPropertiesTest.env0006_02_malformedValuesNeverReachExceptionChainsOrCapturedStreams` | PASS |
| `CALLIOPE-ENV-0007.01` | `HarmoniaEnvironmentPropertiesTest.env0007_01_nullAndBlankNamesFailBeforeLookup` | PASS |
| `CALLIOPE-ENV-0007.02` | `HarmoniaEnvironmentPropertiesTest.env0007_02_missingEnumTypeFailsEvenWhenAnOptionalDefaultExists` | PASS |
| `CALLIOPE-ENV-0007.03` | `HarmoniaEnvironmentPropertiesTest.env0007_03_accessFailureRemainsDistinctSafeAndCannotUseAnOptionalDefault` | PASS |

## Executed commands and outcomes

| Command | Scope / environment | Outcome |
| --- | --- | --- |
| `timeout --signal=TERM --kill-after=5s 110s mvn -B -ntp -pl calliope -am -Dtest=ConfigurationDeclarationsTest,HarmoniaEnvironmentPropertiesTest -Dsurefire.failIfNoSpecifiedTests=false test` | Java 21; 8 CF and 23 ENV vectors; controlled child-JVM probes | PASS; 31 tests, no failures/errors/skips |
| `timeout --signal=TERM --kill-after=5s 110s mvn -B -ntp -pl calliope -am clean package` | Java 21; clean parent and Calliope build, all active Calliope tests | PASS; 615 tests, no failures/errors/skips |
| `timeout --signal=TERM --kill-after=5s 110s javadoc -Xdoclint:all -Werror -quiet -d calliope/target/apidocs -classpath calliope/target/classes -sourcepath calliope/src/main/java net.fhirfactory.harmonia.frameworks.concurrent net.fhirfactory.harmonia.frameworks.configuration net.fhirfactory.harmonia.model.configuration net.fhirfactory.harmonia.model.operations` | Strict documentation of the four assigned packages | PASS; no doclint warnings or errors |
| `timeout --signal=TERM --kill-after=5s 60s mvn -B -ntp -pl calliope dependency:tree` | Calliope declared dependency boundary | PASS; JUnit Jupiter only in test scope, no new production dependency |
| `javap -classpath calliope/target/calliope-0.1.0-SNAPSHOT.jar -public net.fhirfactory.harmonia.model.configuration.ConfigurationFile net.fhirfactory.harmonia.model.configuration.SolutionOwner net.fhirfactory.harmonia.model.configuration.SoftwareComponentConfigurationFile net.fhirfactory.harmonia.frameworks.configuration.HarmoniaEnvironmentProperties && javap -classpath calliope/target/calliope-0.1.0-SNAPSHOT.jar -private -c net.fhirfactory.harmonia.frameworks.configuration.HarmoniaEnvironmentProperties` | Packaged public declarations and environment API/bytecode | PASS; expected accessors and strict normalization/parser paths inspected |
| `timeout --signal=TERM --kill-after=5s 600s mvn -B -ntp clean verify` | Full 61-module reactor and live integration suites | **TIMEOUT**, exit `124` after 600 seconds while processing module 53, `kleio-persistence`; no overall reactor result established |

Earlier bounded full-reactor attempts of 480 and 580 seconds are recorded in the preserved [45-vector Test Report](calliope-increment-2a-test-report.md). The present 600-second attempt was made for this changed exact candidate as required by Task 000.004; no unchanged retry followed. The timeout is not a test failure or a pass.

## Outstanding DR-8 and System gates

The full-reactor outcome remains `TIMEOUT` and integrated readiness is `UNRESOLVED`. No composed runtime or Paradeigma System environment was started. Under System Test Plan `000.006`, the following remain open for the exact integrated candidate and require their maintained environments and attributable Solution Architect disposition if unmet: every K01–K11 witness; all Kybernetes cases and vectors across CP-1–3; THEMIS-RECOV-0004 (TF-SY03); LOGGING-SYSTEM-0002; and any expressly carried Kleio witnesses. No 2B SC vectors were commenced. Calliope PASS does not close these gates or establish AC-11 solution-wide acceptance.

The final same-source package rerun and regenerated JAR hash are recorded in the [final verification addendum](ai-agent-reports/20261226T032005Z-bl-0016-increment-2a-supplement-final-verification.md).