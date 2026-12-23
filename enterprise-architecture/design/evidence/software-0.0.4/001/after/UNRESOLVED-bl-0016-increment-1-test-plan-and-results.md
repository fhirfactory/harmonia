<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0016 Increment 1 — Test Plan and Execution Results

**Target:** prospective `software-0.0.4/001` · **Backlog:** BL-0016 revision 000.002 · **Architecture:** 1.1.48 · **Status:** evidence for review; no acceptance claimed.

## Verification plan

The plan applies the [System Test Plan revision 000.003](../../../../../testing/plans/system-test-plan.md), the BL-0016 Increment 1 criteria, and the Harmonia Implementation Guide. Verification is limited to this model-only increment and the integrated existing solution; it does not close the outstanding Kleio, Paradeigma, predecessor-sequencing or later-increment obligations.

| Criterion | Verification | Evidence/outcome |
| --- | --- | --- |
| 79-type fidelity and hierarchy | Compare the authorised source inventory; exercise imported `HierarchyTest` against the classpath. | Exact 79-type inventory, expected inheritance and abstractness, `CompositeBusinessElement` support, and no `Junction`; PASS. |
| Element dependency closure and typed relationships | Run the imported Element, digest, reference and relationship tests in source and target; inspect packaged types and core bytecode boundary. | 30 shared imported test suites / 85 tests pass in both source and target; core bytecode has no dependency on `model.cim`; PASS. |
| Sealed datatype family and content | Run imported datatype tests and the Harmonia-authored `ArchiMateModelIncorporationInvariantTest`. | Exact 37-type datatype package and exact permitted members of sealed `DataValue`; PASS. |
| Core API compatibility | Preserve the three differing Harmonia implementations; run the complete module and solution test suites. | No core source changes; initial full Calliope and reactor tests passed. After the documentation-only correction, the affected Calliope suite was rerun and passed; the full reactor was not rerun because no executable semantics changed. |
| Exclusion and dependency checks | Inspect the package inventory, JAR and Calliope dependency tree. | No concrete healthcare composite or listed future Mechane capability packaged; Calliope has only JUnit test-scope dependencies; PASS. |
| Integrated regression | Run the full repository Maven test suite. | 61 modules, 190 suites, 2,184 tests, zero failures/errors/skips; PASS, with the warning below. |

## Executed runs

Environment for Harmonia runs: Linux `7.0.0-44-generic`, OpenJDK `21.0.13.1`, Maven `3.8.7`. All commands were bounded; the longest, full reactor run, completed in approximately 2 minutes 40 seconds.

| Command | Source / scope | Result |
| --- | --- | --- |
| `mvn -B -ntp test` | Isolated archive of HCIM revision `3c03750a6863b2c48343c4fbe8c4e19fd846b6cf`; source checkout remained read-only. | PASS · 537 tests, 0 failures, 0 errors, 0 skipped. The 30 selected Increment 1 suites account for 85 tests, all passing; the source run also exercised excluded composite tests which were not imported. |
| `mvn -B -ntp test -pl calliope` | Fresh archive of Harmonia baseline `23065613a01afa858908926723505eb9e1c043af`, plus the 160 imported files and the new invariant test; no HCIM checkout on classpath. | PASS · compiled 249 main and 71 test source files; 539 tests, 0 failures/errors/skips. |
| `mvn -B -ntp test` | Harmonia working candidate, full 61-module reactor. | PASS · 190 suites, 2,184 tests, 0 failures/errors/skips. |
| `mvn -B -ntp package -pl calliope` | Harmonia Calliope candidate. | PASS · 539 tests, 0 failures/errors/skips; produced `calliope/target/calliope-0.1.0-SNAPSHOT.jar`. |
| `mvn -B -ntp dependency:tree -pl calliope` | Calliope Maven dependency graph. | PASS · only `junit-jupiter:5.10.2` and its transitive test-scope dependencies; no new runtime or Harmonia-module dependency. |
| `mvn -B -ntp -pl calliope -am test` | Current candidate after the documentation-only correction. | PASS · 539 tests, 0 failures, 0 errors, 0 skipped. |
| `javadoc -quiet -Xdoclint:all --release 21 -d calliope/target/documentation-correction-apidocs -classpath calliope/target/classes -sourcepath calliope/src/main/java -subpackages net.fhirfactory.harmonia.model.cim` | Current Calliope CIM production packages. | PASS · exit 0, no Javadoc/doclint diagnostics; generated `calliope/target/documentation-correction-apidocs/index.html` is non-empty. |

The Maven `javadoc:javadoc` CLI invocation exited successfully but reported that the report goal was skipped; it is not counted as generation evidence. The direct JDK `javadoc` command above performed the generation and doclint verification.

The full reactor emitted one Surefire warning from `kleio/kleio-persistence`: `Corrupted channel by directly writing to native stream in forked JVM 1`. Its dumpstream contains separator lines and JGroups `GMS` address lines. The run nevertheless completed with `BUILD SUCCESS`, all tests passed, and no Kleio source was changed. The warning is recorded as a harness/output observation; its cause has not been independently diagnosed. The full reactor was not repeated after the documentation-only correction.

The packaged JAR contains exactly 79 top-level ArchiMate classes, 37 top-level datatype classes and 11 top-level generic CIM support classes. It contains none of `CarePlan`, `Encounter`, `Patient`, `PractitionerRole`, `SoftwareComponent`, `OperationalState`, `OperationalStatusEnum`, `MechaneSoftwareComponent`, `MechaneErgon`, `MechaneWorker`, `ProcessingPlant` or `Workshop`. The three imported fixture resources were present in the test resource output and exercised by the passing tests.

## Not executed / remaining

- Independent verification by a reviewer has not yet occurred; this record is for that subsequent review.
- No separate deployed Paradeigma/System workload was run. This model-only increment adds no runtime integration; integrated Paradeigma obligations remain open under Architecture 1.1.48/001 DR-24 and the BL-0016 specification.
- The initial candidate had an educational Javadoc coverage gap. The follow-up correction added semantic documentation and copyright headers; current verification shows generated Javadocs and no executable-token differences. Independent verification and Solution Architect disposition remain pending before any acceptance claim.
- The direct software predecessor/release sequence for prospective `software-0.0.4` remains unresolved; `software-0.0.3/001` remains pending for BL-0015/Kleio. No release allocation or acceptance is inferred.