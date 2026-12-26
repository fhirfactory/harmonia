Report-Produced-At: 2026-12-26T00:14:42.031461Z

Event source: architecture_review_evidence.emit_record system UTC clock immediately after completed initial Report emission; field/filename synchronization is provenance maintenance.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0016 Increment 1 · Independent verification Report

Codex to Mark Hunter, Solution Architect · [Task](../../before/ai-agent-tasks/unresolved-bl-0016-increment-1-independent-review.md) · [Pending software-0.0.4/001](../../../../../review/software-0.0.4/hcrl-software-0.0.4-001.pending.md) · DR-1, DR-2 and DR-4

**Recommendation · ACCEPT WITH QUALIFICATIONS for BL-0016 Increment 1 only.** The import and exercised integration criteria pass. Use the independently verified test population below. Preserve the historical count discrepancy, unresolved provenance and separate release gates for Solution Architect review.

## Candidate and run bindings

- Harmonia `fhirfactory/harmonia` branch `feature/BL-0016-Mechane-Foundation`, initially clean HEAD `7b5073e505461dc4eb7ab3a1b560ed18fd5da037`, tree `2971c43d45402c97a531ee3bdc72a43256c71ae4`. This entire tree binds the root runs, including all 61 reactor POMs, resources, tests and configuration. No source or build changes during review. The [complete Architecture 1.1.50/001](../../../../../register/1.1.50/hcrl-1.1.50-001.complete.md) preserves [1.1.48 DR-4–7 and DR-24](../../../../../register/1.1.48/hcrl-1.1.48-001.complete.md#dr-4). Applied BL-0016 000.004 and Calliope Test Plan 000.002 while retaining the original 000.002 assignment history.
- Comparison base `23065613a01afa858908926723505eb9e1c043af` is the pre-import feature baseline. Used its root POM and entire Calliope directory in an isolated Git archive. This comparison establishes no release predecessor.
- HCIM `fhirfactory/harmonia-canonical-model`, `feature/hcim-candidate-model`, independently archived commit `3c03750a6863b2c48343c4fbe8c4e19fd846b6cf`, tree `c59153c4b79e6f385045daa09b36e80e2f9d1a7f`, including its own POM. Neither comparison used sibling working files as build inputs.
- Linux amd64 7.0.0-44-generic, Ubuntu OpenJDK 21.0.13.1, Maven 3.8.7, UTF-8, default reactor configuration without profile, test filter or skip overrides. No user settings.xml or project .mvn override. Maven global settings SHA-256 `20a89dcbcab99b87fbce06e10329d3f43bb72f8c464f95c5909fa1564dc6eab3`, Testcontainers properties `156ed05d6627d27633ff296e2dda132aa6ad18836b4aafe40beaf18364587a4f`. Docker 29.1.3 via local socket for the permitted retry.

## Acceptance criteria and verification

**AC-1 · PASS.** Resolved all 160 unique rows of the [import register](../import-reconciliation-register.md) against both trees. The entire Calliope delta consists of those files and one new Harmonia invariant test. Under `calliope/src` the original source suffixes and Java packages are unchanged. No package rename, POM edit or dependency substitution was needed. The 79 ArchiMate, 37 datatype and 11 support files include abstract CompositeBusinessElement. The other 33 files are 30 Java test classes and three TSV fixtures. All 157 Java files start with the requested 2026 Mark Hunter GPL-3.0-or-later SPDX header. No prior Java attribution was displaced. Root licences match byte for byte as recorded in [source provenance](../UNRESOLVED-bl-0016-increment-1-source-provenance.md).

**AC-2 · PASS.** Compared ordered javac 21 scanner token kinds and exact token text including literals for every Java pair. Zero differences. Tests match byte for byte after removing the added header line. All fixture bytes match both source and copied test output. No unauthorised behaviour change identified. The pinned source run (`mvn -B -ntp test`) passed 537 tests across 71 suites. Only 85 cases in 30 suites belong to the import. Compared suite names and per-suite case name multisets with the clean Harmonia run. All 85 passed on both sides. The remaining source cases supply no imported coverage claim.

| Increment 1 verification in [the original plan](../UNRESOLVED-bl-0016-increment-1-test-plan-and-results.md) | Independent findings |
| --- | --- |
| Hierarchy and constructors | PASS · HierarchyTest checks exact membership, ancestry, abstract types and absence of Junction. ElementDigestIntegrationTest checks constructor forwarding. |
| Element closure and relationships | PASS · ElementInspectionTest, InternalReferenceTest, ElementDigestMatchingTest, RelationshipTest and DataConceptAspectTest cover traversal, missing or out-of-scope references, duplicate IDs, cycles, shared occurrences, ordered matching, qualifications and endpoints. |
| Datatypes and content | PASS · FhirR5CorrespondenceTest and datatype suites exercise fixture correspondence, temporal precision, primitive metadata, cardinality and invalid ranges. Harmonia independently asserts the sealed family. |
| Core compatibility | PASS · Existing Content, InformationRepresentation and AuthorisationProfileItem differ from HCIM as expected. All three retain Harmonia bytes. No existing core source changed. |
| Exclusions and dependencies | PASS · See AC-3. |
| Integrated regression | PASS · Independent root execution and population reconciliation below. |

**AC-3 · PASS.** The clean Java 21 reactor built Calliope with no sibling checkout on its test classpath. `mvn -B -ntp -pl calliope -am dependency:tree` shows JUnit Jupiter 5.10.2 and transitives at test scope only. Compared the JAR inventory to the production mappings. All 127 top-level CIM classes match, with zero duplicate entries among 273 total classes. No clinical composites, Mechane or runtime classes were imported. `jdeps -verbose:class -filter:none` resolves only java.base and java.xml outside Calliope. CIM uses core Topic, TopicMask and InformationUnitReference. No reverse core-to-CIM edge, CDI provider or service dependency was found.

**DR-2 · PASS for the correction.** Direct `javadoc -quiet -Xdoclint:all --release 21` using calliope/target/classes, calliope/src/main/java and `-subpackages net.fhirfactory.harmonia.model.cim` generated an index and no diagnostics at default and package visibility. All 127 production files have documentation. Sampled ApplicationComponent's model/runtime distinction, Element's traversal and validation failures, Checks' metadata constraints and FhirDateTime precision handling. The longest imported file is 282 lines. The correction preserves the public API. No additional process, transport, retry or recovery mechanism is involved.

## Harmonia integration and AC-11

Ran `mvn -B -ntp -f <base>/calliope/pom.xml clean test` against the pre-import archive. All 452 cases across 38 suites passed. Matched each suite and its test names against the candidate. All 452 passed again, including Topic and mask semantics, OperationalReferenceTest component identity and invalid inputs, InformationUnit identity, revisions and digest, Pragma assembly and adapter compatibility. The two additional Harmonia tests in ArchiMateModelIncorporationInvariantTest check source package and type exclusions and the exact 22 permitted DataValue subtypes. Together with 85 imported tests, these account for all 539 cases in 69 Calliope suites. The imported tests also exercise Harmonia core in the destination. No downstream Java module directly imports the new CIM package. Wider regression tests therefore exercise existing consumers of the preserved core.

Calliope 000.002 allocates all 81 numbered vectors to later work. PR (26), OS (4), CO (2) and HB (2) belong to 2A. SC (47) belongs to 2B. MC-01–06 remain future System scenarios. None is an Increment 1 execution or skip. Applied the integrated checks here through the clean reactor lifecycle, dependency inspection and separate comparison runs. The original Increment 1 plan above supplies the focused coverage.

## Independent execution record

The Solution Architect reported prior inspection and a successful `mvn -B -ntp clean verify`. That account is separate from both the earlier implementation evidence and the following independent observations.

1. Root `mvn -B -ntp clean verify` under sandbox restrictions ended with build failure after 11.849 s. Surefire reported 737 tests, zero assertion failures, eight errors and zero skips. Themis Central could not open sockets in JGroupsControlChannelTest, OidcJwtVerifierTest and PostgresMemberProbeTest. ReleaseOccurrenceTest could not access Docker via Testcontainers. Remaining modules did not run. The environment prevented a solution verdict.
2. Repeated the exact root command with socket and Docker access on unchanged software at 2026-12-25T23:53:48Z. All seven socket errors and the Docker error cleared. Both attempts had a 550 s command bound. The second run reached module 18 and completed 175 suites (1,065 tests, zero failures, errors or skips), including KybernetesDistributedControlPlaneLiveIT and KleioInvocationLiveIT. TIMEOUT at 550 s during HostLocalThemisAuthorisationLiveIT. GNU timeout terminated the command (exit 124), with no remaining Java process. The overall time bound expired while suites were still progressing. The unfinished case and reactor outcome remained unknown for this attempt.
3. Repeated the complete command from the root with the same access at 2026-12-26T00:03:13Z. The observed Themis live suites alone consumed over 300 s. Increased the overall bound to 1,200 s to accommodate both live modules and the remaining reactor while monitoring progress. Only this run contributes to the following totals.

**AC-11 · PASS for Increment 1 integrated regression.** Exit 0, BUILD SUCCESS at 2026-12-26T00:14:08Z after 10 min 54 s. All 61 reactor projects succeeded. Fifteen produced test reports. Counted XML suite totals and testcase elements, cross-checked against Maven summaries. Counts represent executions, including parameterised cases.

| Subsystem | Surefire suites / tests | Failsafe suites / tests |
| --- | ---: | ---: |
| Calliope | 69 / 539 | 0 / 0 |
| Themis | 27 / 198 | 7 / 7 |
| Echo | 29 / 152 | 0 / 0 |
| Kybernetes | 34 / 140 | 6 / 22 |
| Kleio | 16 / 63 | 0 / 0 |
| **Total** | **175 / 1,092** | **13 / 29** |

**188 suites, 1,121 tests, 0 failures, 0 errors, 0 skipped.** Themis Central exercised bootstrap, journal reconciliation, central/satellite propagation, process recovery, Keycloak, member probing and PostgreSQL HA. Kybernetes Central exercised Kleio authority and invocation, distributed control, HA failover, host-local authorisation and target revision storage. All seven cases in the previously interrupted suite passed. Observed images included postgres:16.5, postgres:16-alpine, quay.io/keycloak/keycloak:26.0.0 and testcontainers/ryuk:0.14.0. The two Echo LiveIT classes were outside default discovery. No separate execution is claimed for them. Maven warned of 27 empty JARs. A successful package build alone supplies no behavioural coverage. Kleio persistence again emitted a Surefire native stream warning with GMS output. Its 35 tests passed. The warning remains open.

**Earlier population discrepancy.** The previous test-phase report states 190 suites and 2,184 tests. In this run the 175 Surefire suite rows and 15 module summary rows each account for the same 1,092 executions. Adding them reproduces 190 rows and 2,184 counts exactly. This suggests duplicate counting. The earlier raw log was unavailable in the iteration evidence, so the original calculation remains unverified. There is no corresponding removal of tests or change in reactor POMs. The independent XML totals above are the basis for this recommendation. No regression was observed in the exercised capabilities.

## Qualifications and deferred verification

- The iteration layout check (`architecture_review_evidence.py --version software-0.0.4 --iteration 001`) returns **FAIL** for the four existing implementation and documentation-correction Task/Report records. Their bold event labels are unrecognised and the original event times remain unresolved. This review's Task entry time and prefix are also **UNRESOLVED**, as is the earlier Increment 2 design Task event. DR-4 requires separate Solution Architect treatment before closure. No time was inferred or Architecture exception reused.
- No deployed Paradeigma campaign was performed. K01–K11, the full K12 System witnesses, remaining K13 release evidence obligations, any expressly carried Kleio witnesses and software predecessor sequencing remain with the [System gate](../../../../../../testing/plans/system-test-plan.md#integrated-paradeigma-gate) and DR-3. No infrastructure incident or warning is adjudicated here. Increment 2A and subsequent increments remain unstarted by this review.
- This is an independent recommendation for the import only. The Solution Architect retains disposition of DR-1 and DR-2. No implementation, test changes, architectural change, software acceptance, allocation, Git mutation or publication was performed.
