<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0016 Increment 2A supplementary candidate inventory

## Candidate identity

- HCRL target and evidence iteration: `software-0.0.4/001`; this candidate inventory allocates no release and supplies no acceptance.
- Operative assignment: [Task revision 000.004](junie-bl-0016-2a.v000.004.md), issued under [DR-9](../../../../review/software-0.0.4/hcrl-software-0.0.4-001.pending.md#dr-9).
- Baselines: Architecture `1.1.50`; [BL-0016 revision 000.005](../../../../../backlog/BacklogItem-0016-Mechane-Foundation.v000.005.md); [Design Note 000.005](../../../../../implementation/bl-0016-increment-2-design-note.v000.005.md); [Calliope Test Plan 000.005](../../../../../testing/plans/calliope-test-plan.v000.005.md); [System Test Plan 000.006](../../../../../testing/plans/system-test-plan.md).
- Repository branch: `feature/BL-0016-Mechane-Foundation`; accepted Increment 1 base `HEAD`: `7b5073e505461dc4eb7ab3a1b560ed18fd5da037`.
- The 14-file Increment 2A implementation/test inventory and its original [candidate inventory](calliope-increment-2a-candidate-inventory.md) remain unchanged. Each of its 14 source/test SHA-256 values was rechecked against that inventory before this supplement was reported. Its [45-vector Test Report](calliope-increment-2a-test-report.md) is preserved unchanged.
- This supplement adds the seven files below. The combined candidate has 21 Calliope source/test files: 14 preserved and 7 supplementary.

## Supplementary source and artifact hashes

| Kind | Path | SHA-256 |
| --- | --- | --- |
| Production | `calliope/src/main/java/net/fhirfactory/harmonia/model/configuration/ConfigurationFile.java` | `8970a33832f597efc6ee5d400b02edcb88fcf27bc98fcdf86da7f85fb8948299` |
| Production | `calliope/src/main/java/net/fhirfactory/harmonia/model/configuration/SolutionOwner.java` | `472b51357ab91f878e5434ad95d0f890ea14e65279dcde238dc478af769f0cb8` |
| Production | `calliope/src/main/java/net/fhirfactory/harmonia/model/configuration/SoftwareComponentConfigurationFile.java` | `4756ed938cc6a605f896211cc8de2a85987c788d4b1c09c84ef46b85891e7e18` |
| Production | `calliope/src/main/java/net/fhirfactory/harmonia/frameworks/configuration/HarmoniaEnvironmentProperties.java` | `5627f296dab3e62a89ac27f7265b09a87f0bf7493a00e3b9da4484b717dfbd42` |
| Test | `calliope/src/test/java/net/fhirfactory/harmonia/model/configuration/ConfigurationDeclarationsTest.java` | `f0e230442aaaf4311c4decb7c2407defad9ad357f227180d0da7eaf0fc048157` |
| Test | `calliope/src/test/java/net/fhirfactory/harmonia/frameworks/configuration/HarmoniaEnvironmentPropertiesTest.java` | `709aaebb4449cc56a915d65da33796a200d253225e9954e309f10b70f4f9c6ab` |
| Test support | `calliope/src/test/java/net/fhirfactory/harmonia/frameworks/configuration/HarmoniaEnvironmentProbe.java` | `30c4f55a7e3da11995c9768e12651eeedda440c9d73892be8fbdee3f21e2be2e` |
| Artifact | `calliope/target/calliope-0.1.0-SNAPSHOT.jar` | `5ca16fe8428c872af31fae9a67e4197f62060336e41c8af95ad966a358268761` |

The JAR is a local `SNAPSHOT` verification artifact, not an accepted or immutable software release.

## Effective verification configuration

- Java: OpenJDK `21.0.13.1`, Java 21 source/release target, UTF-8; repository environment `en_AU`.
- Maven: `3.8.7`.
- No `pom.xml` or dependency edits. The executed Calliope dependency tree contains JUnit Jupiter only in test scope; no new production dependency was introduced.
- Environment integration tests use bounded child JVMs with cleared inherited environments, controlled synthetic keys, independent captured stdout/stderr, and no parent-process locale or environment mutation.
- The [supplementary Test Report](calliope-increment-2a-supplement-test-report.md) records exact vector dispositions, commands and the unresolved full-reactor/System gates.