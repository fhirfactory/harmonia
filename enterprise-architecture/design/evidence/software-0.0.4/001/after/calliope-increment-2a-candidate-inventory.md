<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0016 Increment 2A candidate source inventory

## Candidate identity

- Software target/evidence boundary: `software-0.0.4/001`; this does not allocate or accept a software release.
- Repository: `fhirfactory/harmonia`; branch `feature/BL-0016-Mechane-Foundation`.
- Base `HEAD`: `7b5073e505461dc4eb7ab3a1b560ed18fd5da037`, the accepted Increment 1 source candidate.
- Candidate implementation consists of the 14 new Calliope source/test files below. Existing Calliope source, `calliope/pom.xml`, root `pom.xml`, native/core models, `Topic`, Increment 1 source and consumers were not edited by this implementation.
- The pre-existing working changes to the pending HCRL, Implementation Guide, System Test Plan, Architecture 1.1.51 review/evidence, Design Note 000.003, progress record, Calliope Test Plan 000.003 and prior provenance records were preserved. The pending HCRL is updated only to record the issued 2A assignment, actual verification and unresolved gates. No Git operation changed branch, index, commit, tag or remote state.

## Exact source and artifact hashes

SHA-256 values bind the added source/test bytes and the produced module JAR. The JAR is a local `SNAPSHOT` build artifact, not an accepted or immutable release artifact.

| Kind | Path | SHA-256 |
| --- | --- | --- |
| Production | `calliope/src/main/java/net/fhirfactory/harmonia/frameworks/concurrent/ProtectedResource.java` | `b3578d40ac9087d0efa6c369a6aceea56ae8776693b87fa595c711633f37e8d1` |
| Production | `calliope/src/main/java/net/fhirfactory/harmonia/frameworks/concurrent/ProtectedResourceTimeoutException.java` | `4cc0ecfa66a81e2852d758ccb95b0e0724836fc572abcf83cc0487c02d421a69` |
| Production | `calliope/src/main/java/net/fhirfactory/harmonia/model/configuration/ConfigurationObject.java` | `040e271a1671a987ee3d859d7514ab11b9d9c8868fb5a7de2110c82c7af81f24` |
| Production | `calliope/src/main/java/net/fhirfactory/harmonia/model/operations/OperationalState.java` | `3101963b3b3de4565695c9426af904750bcc4c7f7442b758aafa9fec60a579b8` |
| Production | `calliope/src/main/java/net/fhirfactory/harmonia/model/operations/OperationalStatusEnum.java` | `454dab34e4d04f5462bffba843fe04bc7d8dba24066d50043f54078e15276da1` |
| Production | `calliope/src/main/java/net/fhirfactory/harmonia/model/operations/Heartbeat.java` | `3a090df92188dd8abadbe52a6b0a190bab7661b023e3097178a8ec100d8a2b09` |
| Production | `calliope/src/main/java/net/fhirfactory/harmonia/model/operations/HeartbeatSnapshot.java` | `673555abcb200a0af772c4a78840dc7b26c47afe341d21d37a79c54cff1affd1` |
| Production | `calliope/src/main/java/net/fhirfactory/harmonia/model/operations/HeartbeatStatusEnum.java` | `2f34eb9373fa732334dd967b0d2821eb170f748cef70129a3e1a7619327ba0c5` |
| Test | `calliope/src/test/java/net/fhirfactory/harmonia/frameworks/concurrent/ProtectedResourceTestSupport.java` | `7f5d3c8b9c119e5377978d116ab7d755c4ef2eb218f87c7e66bc3aed911bc781` |
| Test | `calliope/src/test/java/net/fhirfactory/harmonia/frameworks/concurrent/ProtectedResourceContractTest.java` | `1c3727ec7fbb6a832599b6972bb7933882d94dfe8d0808f10feb3df39f1f3e47` |
| Test | `calliope/src/test/java/net/fhirfactory/harmonia/frameworks/concurrent/ProtectedResourceConcurrencyTest.java` | `1c9fa0876d4e262a5bafa4934b3e1a1b9536476be3900d2c48cbd7177ca2cdf3` |
| Test | `calliope/src/test/java/net/fhirfactory/harmonia/model/configuration/ConfigurationObjectTest.java` | `f0a62ba562d27881d96ab2df7930dfc563d7edc645444a45a4761e66a228009d` |
| Test | `calliope/src/test/java/net/fhirfactory/harmonia/model/operations/OperationalStateTest.java` | `df67641195d40f9a73ba8ffaad7061b0afdc0edd6bf6338dcd01b2ab6c51dad4` |
| Test | `calliope/src/test/java/net/fhirfactory/harmonia/model/operations/HeartbeatTest.java` | `7c51283340f0f4164eb2df56952c658ef97824f9adb81cc0aa93c691044ebe60` |
| Artifact | `calliope/target/calliope-0.1.0-SNAPSHOT.jar` | `3d84e7f1f0dad087c702672f8bd0719772784dec03c18df12eb29006ee49f19d` |

## Effective verification configuration

- Java: OpenJDK `21.0.13.1`, Ubuntu build, Linux `7.0.0-44-generic`, UTF-8, locale `en_AU`.
- Maven: `3.8.7`; no active Maven profiles were reported for Calliope.
- POM configuration inputs: repository `pom.xml` and `calliope/pom.xml`; no POM or dependency edits were made.
- The successful Calliope dependency tree contains JUnit Jupiter only in test scope and no production dependencies. No extra production framework, CDI provider, service or runtime configuration was introduced.
- Candidate package/test command and direct Javadoc command are recorded in [the Test Report](calliope-increment-2a-test-report.md). The root reactor attempts and System-gate status are separately identified there as `TIMEOUT` or unexecuted, not as passing verification.