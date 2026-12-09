<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Themis Foundation Test Plan 000.001 — candidate coverage and readiness

- Initial scope · [software-0.0.0/001][software], Architecture 1.1.29, [BL-0010/000.003][bl10] and [BL-0011/000.003][bl11].
- Assessed code · bef761bd1a3dcb2e34ecadba6a6069c4b3fb770a on feature/BL-0010-Themis-Policy-Repository-Framework.
- Maintained specification · [Themis Test Plan](../../../../../../testing/plans/themis-test-plan.md).
- Identifier correspondence · [Historical case mapping](../../../../../../testing/plans/themis-test-plan.md#historical-case-correspondence). The coverage and readiness observations retain their original candidate scope.
- Vector correspondence · [Maintained bindings](../../../../../../testing/plans/themis-test-plan.md#stable-vector-bindings) define the conditions for full vector identifiers. The legacy example TF-P02-01 corresponds to THEMIS-PASS-0002.01 for a wrong issuer. The assessed results below remain case-level unless an original test assertion specifically establishes a vector condition. Unestablished historical vector correspondence remains unresolved.
- Source record · [Exact pre-relocation plan, gzip](themis-foundation-test-plan.v000.001.md.gz), decompressed SHA-256 86062ecd24be13146882e54824a1f89748ed1cc14d800561b9503fab2ccbb39e. The archive preserves the original planning evidence.
- Origin · [Planning Task][task] and [independent advisory assessment][assessment]. Coverage and readiness describe the pinned candidate.

**Coverage** describes the pinned source: Covered, Partially covered, Not covered, Blocked (Foundation prerequisite missing), or Deferred (accepted downstream allocation). **Readiness** means the scenario can be exercised against a Foundation seam now, needs a Foundation prerequisite, or awaits its stated downstream owner. A new test can be executable now and fail. An unavailable Docker daemon is a runner limitation. It does not defer a requirement. Covered scenarios still run against the exact candidate submitted for acceptance. The [coverage index](../../../../../../testing/plans/themis-test-plan.md#coverage-index) maps the requirements to scenarios. The [existing test references](#existing-test-references) locate the methods named on those scenarios.

## Original execution entry points and infrastructure

Run focused Maven suites with `mvn -B test -pl themis/themis-central -am` and `mvn -B verify -pl themis/themis-central -am` for the existing Failsafe live integrations. Require real Keycloak with PostgreSQL, and live PostgreSQL primary plus synchronous streaming standby under DR-5. Observe replication mode and recovery state. Use test-controlled promotion for the database contract scenario and the supported deployment failover path for the process scenario. Establish required Docker access and loopback permissions before running. At candidate submission also run the applicable full-reactor regression and solution-wide integration/conformance checks under Praxis §6 and record the executable scope. A reactor result only covers the tests it actually runs.

## Implementation prerequisites and Solution Architect decisions

| ID | Scope and required treatment |
| --- | --- |
| P1 | **Central deployment and representative host.** The baseline has Central and Satellite library lifecycle APIs and test-only construction. No supported Central production launcher/wiring or deployable manifest was located, and no representative host couples registration, local decision and the operation. The plan requires the supported Central launch and the representative JVM-local Satellite host. Junie may select ordinary launch/test arrangements under an authorised implementation assignment. Escalate any new process, protocol or deployment boundary that requires architectural authority. The choice of production identity provider remains uncommitted under Architecture DR-6. |
| P2 | **Satellite continuing authority and verified recovery.** Current Central source invokes a registration authorizer and subsequent poll checks the registered record. It publishes signed heartbeats periodically. A decision test must exercise current Foundation operation authority, invalidation and legitimate re-establishment. Current tests do not establish those capabilities. Treat missing production binding or lifecycle support as a Foundation prerequisite. |
| P3 | **Governed infrastructure vocabulary.** The checked-in JSON has the synthetic Patient example. Test-authored infrastructure vocabulary and pre-decided fixture permits supply insufficient evidence of accepted release content. Required repository and Satellite control definitions and traceable facts are a Foundation deliverable. Escalate genuinely unestablished authority instead of inventing mappings. |
| Q1 | **Role transition (THEMIS-PASS-0005).** Architecture requires irrevocable predecessor termination when a selected Role changes. If the supported boundary does not identify a transition distinct from an independent issuance, ask the Solution Architect to determine how the governed transition is identified and whether other independently issued scopes are affected. The required outcome for the identified predecessor is settled. |
| Q2 | **Facts, migration and external vocabulary (THEMIS-FACT-0004, THEMIS-FLOW-0001).** Architecture DR-6 reserves in-scope IU-less/pre-persistence fact authority, mask migration and external intents. Confirm the responsible authority and exact approved mapping before exercising the affected real boundary. Known exact-IU Foundation fixture scenarios proceed. |
| Q3 | **Audit uncertainty (THEMIS-BOOT-0004, THEMIS-AUDIT-0003).** Require confirmed mandatory capture for normal success, distinguish a committed change from a failed or unresolved response, and keep control handoff observable. If the affected operation's reconciliation owner or required receipt authority is unestablished, obtain disposition before asserting retry/clearance semantics beyond that contract. |
| Q4 | **Control restoration (THEMIS-RECOV-0003, THEMIS-CENT-0005, THEMIS-RECOV-0004).** Themis owns local withholding, readiness and the required handoff. Kybernetes owns global control and processing permission. DR-6 leaves integrated partition/rejoin freshness and automatic-clearance evidence qualified. Confirm the applicable control authority and retained evidence before integrated clearance testing. |
| Q5 | **Shutdown and recovery timing (THEMIS-CENT-0003, THEMIS-CENT-0004, THEMIS-CENT-0005).** Verify safe transition and authoritative recovery within agreed operational/configured bounds. Architecture gives a configured Satellite heartbeat limit. Where no shutdown/recovery service objective is assigned, record measured times and configured harness limits without inventing an acceptance SLA. |

Production locators: [Central control node][central-node] · [Satellite agent][sat-agent] · [Satellite state][sat-state] · [JDBC store][jdbc] · [Passport service][passport] · [governed definitions][vocabulary] · [deployment tree on the pinned commit](https://github.com/fhirfactory/harmonia/tree/bef761bd1a3dcb2e34ecadba6a6069c4b3fb770a/deployment) · [Paradeigma tree on the pinned commit](https://github.com/fhirfactory/harmonia/tree/bef761bd1a3dcb2e34ecadba6a6069c4b3fb770a/paradeigma).


## Paradeigma and scope carried forward

At the pinned commit Paradeigma has Maven modules and documentation for simulation, journeys and fault injection. The tracked tree has no executable scenario code or test harness. Use Paradeigma to drive the applicable System scenarios when that capability and the real downstream consumers exist, and retain the actual interfaces observed. An equivalent solution-level harness can supply evidence when appropriately authorised. Component suites continue in their owning modules.

The deployed Themis tests THEMIS-CENT-0001, THEMIS-CENT-0002, THEMIS-CENT-0003, THEMIS-CENT-0004, THEMIS-CENT-0005 exercise the Foundation's operational boundary and are required integration evidence. THEMIS-FLOW-0001, THEMIS-AUDIT-0003, THEMIS-RECOV-0004, THEMIS-INTEROP-0001 and THEMIS-FACT-0004 belong to the real downstream integrations under Architecture DR-6 and the backlog delivery boundary. R3 contextual filtering and non-universal temporal/location, graph and scoped-blocking execution stay outside Foundation scope. Current supported policy must still reject unsupported constructs and incomplete authority. Iris administration, production scale tuning, selective replication, precomputation and cross-release negotiation are outside these two backlog specifications.

An execution report is complete when it assigns a result or explicit disposition to every planned scenario, including each blocked/deferred case, and reconciles each acceptance criterion. A planned case, passing build or fixture-only result carries only its actual standing.

## Scenario coverage reconciliation

### [THEMIS-AUTHZ-0001 — Selected Role and composition](../../../../../../testing/plans/themis-test-plan.md#themis-authz-0001)

- **Existing coverage** · Partially covered. C03 and C06 prove composition or Role isolation separately. Extend to join them and assert provenance.
- **Execution readiness** · Now.

### [THEMIS-AUTHZ-0002 — Policy graph validation](../../../../../../testing/plans/themis-test-plan.md#themis-authz-0002)

- **Existing coverage** · Partially covered. C01 and C02 check combined cycle/missing and nested-Role defects. Separate the vectors.
- **Execution readiness** · Now.

### [THEMIS-AUTHZ-0003 — Complete concern/privilege](../../../../../../testing/plans/themis-test-plan.md#themis-authz-0003)

- **Existing coverage** · Partially covered. C04, C05 and M02 prove specific cases. Extend the truth table.
- **Execution readiness** · Now.

### [THEMIS-AUTHZ-0004 — Label coverage within one concern](../../../../../../testing/plans/themis-test-plan.md#themis-authz-0004)

- **Existing coverage** · Covered. C04. Reuse.
- **Execution readiness** · Now.

### [THEMIS-AUTHZ-0005 — Additive Role evaluation](../../../../../../testing/plans/themis-test-plan.md#themis-authz-0005)

- **Existing coverage** · Not covered. C05 supplies one item only. Add end-to-end PDP vectors.
- **Execution readiness** · Now.

### [THEMIS-AUTHZ-0006 — Unsupported selected composition](../../../../../../testing/plans/themis-test-plan.md#themis-authz-0006)

- **Existing coverage** · Partially covered. C02 and C07 exercise unsupported cases without the adequate nested companion grant. Extend.
- **Execution readiness** · Now.

### [THEMIS-AUTHZ-0007 — Authored envelope validation](../../../../../../testing/plans/themis-test-plan.md#themis-authz-0007)

- **Existing coverage** · Partially covered. M01, M03 and C12–C14. Extend missing envelope vectors.
- **Execution readiness** · Now.

### [THEMIS-AUTHZ-0008 — Grouped PDP](../../../../../../testing/plans/themis-test-plan.md#themis-authz-0008)

- **Existing coverage** · Partially covered. C09 and C10 cover empty and mixed policy denial. Extend ordered and authority variants.
- **Execution readiness** · Now.

### [THEMIS-FACT-0001 — Request validator](../../../../../../testing/plans/themis-test-plan.md#themis-fact-0001)

- **Existing coverage** · Covered. C08. Reuse for the precisely tested vectors.
- **Execution readiness** · Now.

### [THEMIS-FACT-0002 — Request fact integrity](../../../../../../testing/plans/themis-test-plan.md#themis-fact-0002)

- **Existing coverage** · Partially covered. C08, C11 and C11B demonstrate subsets. Extend with independently fixed facts and unavailable/exception vectors.
- **Execution readiness** · Now.

### [THEMIS-FACT-0003 — Exact security Topic matching](../../../../../../testing/plans/themis-test-plan.md#themis-fact-0003)

- **Existing coverage** · Partially covered. M02 and C04/C08 prove isolated comparisons. Add the integrated paired case.
- **Execution readiness** · Now.

### [THEMIS-HOST-0001 — Host guard](../../../../../../testing/plans/themis-test-plan.md#themis-host-0001)

- **Existing coverage** · Partially covered. A04/A05 exercise one synthetic DENY and one one-member PERMIT. Extend.
- **Execution readiness** · Now.

### [THEMIS-HOST-0002 — Representative JVM host boundary](../../../../../../testing/plans/themis-test-plan.md#themis-host-0002)

- **Existing coverage** · Blocked. A04/A05, C10/C11 and S01/S02 are separate seams. A representative host must wire them together.
- **Execution readiness** · After P1.

### [THEMIS-FACT-0004 — Real IU authority and Krites](../../../../../../testing/plans/themis-test-plan.md#themis-fact-0004)

- **Existing coverage** · Deferred. None. The fixture is covered by THEMIS-FACT-0001, THEMIS-FACT-0002, THEMIS-FACT-0003.
- **Execution readiness** · Owning IU/consumer/Krites integration and Q2 under Architecture DR-6.

### [THEMIS-PASS-0001 — Keycloak → Central → Satellite](../../../../../../testing/plans/themis-test-plan.md#themis-pass-0001)

- **Existing coverage** · Partially covered. K01 and L01 exercise adjacent paths using different issuances/fixtures. Extend the joined case.
- **Execution readiness** · Now at component boundaries with live provider and fixture host.

### [THEMIS-PASS-0002 — Identity verifier and issuance gate](../../../../../../testing/plans/themis-test-plan.md#themis-pass-0002)

- **Existing coverage** · Partially covered. I01/I02 and K01 check several verifier outcomes separately from issuance. Extend, including exact wrong-issuer control.
- **Execution readiness** · Now.

### [THEMIS-PASS-0003 — Governed assignment and eligibility](../../../../../../testing/plans/themis-test-plan.md#themis-pass-0003)

- **Existing coverage** · Partially covered. K01 checks combined/nonexistent Role after SQL-seeded eligibility. H01 shows a governed grant. Extend.
- **Execution readiness** · Now.

### [THEMIS-PASS-0004 — Renewal, expiry and current authority](../../../../../../testing/plans/themis-test-plan.md#themis-pass-0004)

- **Existing coverage** · Partially covered. K01 and X03 prove same-Role renewal and verifier expiry. Extend unavailable and boundary cases through the lifecycle.
- **Execution readiness** · Now.

### [THEMIS-PASS-0005 — Selected Role transition](../../../../../../testing/plans/themis-test-plan.md#themis-pass-0005)

- **Existing coverage** · Blocked. K01 issues two Passports and renews the first after the second. No identified Role-switch transition provides the required premise.
- **Execution readiness** · After Foundation Role transition and Q1 if applicable.

### [THEMIS-PASS-0006 — Eligibility withdrawal and explicit revocation](../../../../../../testing/plans/themis-test-plan.md#themis-pass-0006)

- **Existing coverage** · Partially covered. H01 proves Central stale after withdrawal. L01 proves Satellite refusal after direct ledger revoke. Extend joined propagation and regrant.
- **Execution readiness** · Now at the component boundary using controlled authorisation ports.

### [THEMIS-PASS-0007 — Lifecycle concurrency and repeat operations](../../../../../../testing/plans/themis-test-plan.md#themis-pass-0007)

- **Existing coverage** · Not covered. K01 and H01 are sequential. Add races and replay.
- **Execution readiness** · Now.

### [THEMIS-PASS-0008 — Passport/snapshot verifier](../../../../../../testing/plans/themis-test-plan.md#themis-pass-0008)

- **Existing coverage** · Covered. X01–X04 cover these direct verifier vectors. Operational rotation is THEMIS-SATL-0007.
- **Execution readiness** · Now.

### [THEMIS-REPO-0001 — PostgreSQL competing updates](../../../../../../testing/plans/themis-test-plan.md#themis-repo-0001)

- **Existing coverage** · Covered. H01 at the in-JVM service boundary. Run separate process THEMIS-CENT-0002 as well.
- **Execution readiness** · Now with live HA.

### [THEMIS-REPO-0002 — Policy load and retrieval authority](../../../../../../testing/plans/themis-test-plan.md#themis-repo-0002)

- **Existing coverage** · Partially covered. H01 denies null-Passport load and covers permitted path. Add wrong Role, read and state assertions.
- **Execution readiness** · Now at component boundary.

### [THEMIS-REPO-0003 — Known-result operation-ID replay](../../../../../../testing/plans/themis-test-plan.md#themis-repo-0003)

- **Existing coverage** · Partially covered. H01 tests same digest/actor and changed actor at the store. Extend changed payload and supported service retry boundary.
- **Execution readiness** · Now.

### [THEMIS-REPO-0004 — Commit acknowledgement lost after durability](../../../../../../testing/plans/themis-test-plan.md#themis-repo-0004)

- **Existing coverage** · Not covered. H01 repeats after known success. Add response fault.
- **Execution readiness** · Now with live HA and controlled response seam.

### [THEMIS-REPO-0005 — Commit interrupted before durability](../../../../../../testing/plans/themis-test-plan.md#themis-repo-0005)

- **Existing coverage** · Not covered. None. Add variant distinct from post-commit loss.
- **Execution readiness** · Now with live HA.

### [THEMIS-REPO-0006 — Indeterminate commit and unavailable reconciliation](../../../../../../testing/plans/themis-test-plan.md#themis-repo-0006)

- **Existing coverage** · Not covered. H01 has no lost response or unavailable lookup. Add cases.
- **Execution readiness** · Now with live HA.

### [THEMIS-REPO-0007 — Single PostgreSQL member loss](../../../../../../testing/plans/themis-test-plan.md#themis-repo-0007)

- **Existing coverage** · Partially covered. H01 verifies retained state via newly constructed service. Add assertions during transition. THEMIS-CENT-0004 covers the deployed failover path.
- **Execution readiness** · Now with live HA.

### [THEMIS-SATL-0001 — Native transport](../../../../../../testing/plans/themis-test-plan.md#themis-satl-0001)

- **Existing coverage** · Partially covered. T01 exercises only allowed channels and one membership latch. Extend.
- **Execution readiness** · Now with local sockets.

### [THEMIS-SATL-0002 — Registration with live transport](../../../../../../testing/plans/themis-test-plan.md#themis-satl-0002)

- **Existing coverage** · Partially covered. L01 checks allowed fixture registration only. Extend negative cases at the current seam.
- **Execution readiness** · Now for registration seam; THEMIS-SATL-0003 covers continuing Foundation authority.

### [THEMIS-SATL-0003 — Continuing control-operation authority](../../../../../../testing/plans/themis-test-plan.md#themis-satl-0003)

- **Existing coverage** · Blocked. L01 does not exercise it. Baseline has a fixture registration binding and a registered-record check for polls.
- **Execution readiness** · After P2 and P3.

### [THEMIS-SATL-0004 — Atomic replacement while deciding](../../../../../../testing/plans/themis-test-plan.md#themis-satl-0004)

- **Existing coverage** · Partially covered. S01 checks sequential blocking/old snapshot and L01 covers final changed result. Extend deterministic concurrent handover.
- **Execution readiness** · Now at component boundary.

### [THEMIS-SATL-0005 — Invalid control material and retained state](../../../../../../testing/plans/themis-test-plan.md#themis-satl-0005)

- **Existing coverage** · Partially covered. X01/X02 test verifier rejections. S02 contains no invalid snapshot. Add agent/state regression assertions.
- **Execution readiness** · Now for isolated negative vectors; production rejoin follows THEMIS-SATL-0008.

### [THEMIS-SATL-0006 — Bounded disconnected operation](../../../../../../testing/plans/themis-test-plan.md#themis-satl-0006)

- **Existing coverage** · Partially covered. S01 uses a local authoriser without transport and S02 checks a +31s timeout for a 30s bound. Extend channel observation and boundary vectors.
- **Execution readiness** · Now.

### [THEMIS-SATL-0007 — Deployment-managed rotation](../../../../../../testing/plans/themis-test-plan.md#themis-satl-0007)

- **Existing coverage** · Blocked. X01/X04 cover trust retirement only. Operational rotation needs the real deployment/configuration boundary.
- **Execution readiness** · After P1 and supported Foundation trust configuration.

### [THEMIS-SATL-0008 — Agent restart and authorised rejoin](../../../../../../testing/plans/themis-test-plan.md#themis-satl-0008)

- **Existing coverage** · Blocked. L01 does not disconnect or restart. S01 stages an internal refresh.
- **Execution readiness** · After P1/P2.

### [THEMIS-SATL-0009 — Current policy under still-valid Passport](../../../../../../testing/plans/themis-test-plan.md#themis-satl-0009)

- **Existing coverage** · Covered. L01 for fixture-authorised update. THEMIS-VOCAB-0004 covers actual governed vocabulary/management evidence.
- **Execution readiness** · Now with live component fixture.

### [THEMIS-BOOT-0001 — Restricted deployment identity](../../../../../../testing/plans/themis-test-plan.md#themis-boot-0001)

- **Existing coverage** · Partially covered. B01 uses a valid pre-populated store and fixture identity. Add unavailable-boundary and negative identity/scope cases.
- **Execution readiness** · Now through bootstrap/recovery component seams.

### [THEMIS-BOOT-0002 — Initial governed load](../../../../../../testing/plans/themis-test-plan.md#themis-boot-0002)

- **Existing coverage** · Partially covered. H01 performs initial load and B01 checks retained credentials. Extend pre-load and interrupted-load negatives.
- **Execution readiness** · Now at component boundaries.

### [THEMIS-JOURNAL-0001 — Journal replay and write isolation](../../../../../../testing/plans/themis-test-plan.md#themis-journal-0001)

- **Existing coverage** · Partially covered. J01–J03 and B02 cover replay, tamper, truncation and throwing append. Extend intact wrong-key and protection vectors.
- **Execution readiness** · Now.

### [THEMIS-JOURNAL-0002 — Failed essential evidence capture](../../../../../../testing/plans/themis-test-plan.md#themis-journal-0002)

- **Existing coverage** · Partially covered. B02 counts callback calls after a throwing append. It does not assert the signal or post-commit path.
- **Execution readiness** · Now.

### [THEMIS-AUDIT-0001 — Normal audit before mutation](../../../../../../testing/plans/themis-test-plan.md#themis-audit-0001)

- **Existing coverage** · Not covered. H01, K01 and L01 use confirmation callbacks that return true. Add port failures.
- **Execution readiness** · Now with controlled audit port.

### [THEMIS-AUDIT-0002 — Normal audit after mutation](../../../../../../testing/plans/themis-test-plan.md#themis-audit-0002)

- **Existing coverage** · Not covered. Current live tests always confirm audit. Add per-operation fault vectors.
- **Execution readiness** · Now for defined local outcomes; Q3 governs any unestablished reconciliation protocol.

### [THEMIS-RECOV-0001 — Distinguish a bad replica from authoritative corruption](../../../../../../testing/plans/themis-test-plan.md#themis-recov-0001)

- **Existing coverage** · Not covered. X02 covers signature rejection only. S02 is expiry only. Add distinct operational assertions.
- **Execution readiness** · Now at local ports; production exercise also depends on P1.

### [THEMIS-RECOV-0002 — Loss of both HA members](../../../../../../testing/plans/themis-test-plan.md#themis-recov-0002)

- **Existing coverage** · Blocked. H01 loses one member. No composed runtime demonstrating two-member loss and Foundation handoff was identified.
- **Execution readiness** · After P1 and supported Foundation loss detection/hand-off.

### [THEMIS-RECOV-0003 — Verified restoration and permission gate](../../../../../../testing/plans/themis-test-plan.md#themis-recov-0003)

- **Existing coverage** · Partially covered. B01 switches the permission flag for successful steps but does not assert rejected transitions. Execute readiness negative vectors through current seams.
- **Execution readiness** · Now for gate seams; deployed restoration is THEMIS-CENT-0005 and integrated clearance is THEMIS-RECOV-0004.

### [THEMIS-BOOT-0003 — Operational versus immutable bootstrap content](../../../../../../testing/plans/themis-test-plan.md#themis-boot-0003)

- **Existing coverage** · Partially covered. B01 checks mode isolation only. Add attempted expansion and evidence substitution.
- **Execution readiness** · Now through controlled component ports.

### [THEMIS-BOOT-0004 — Interrupted bootstrap/provisioning retry](../../../../../../testing/plans/themis-test-plan.md#themis-boot-0004)

- **Existing coverage** · Not covered. H01 asserts successful provision and count. Add fault/reconciliation case.
- **Execution readiness** · Now for local uncertainty; apply Q3 if recovery ownership is unresolved.

### [THEMIS-CENT-0001 — Central production configuration, startup and readiness](../../../../../../testing/plans/themis-test-plan.md#themis-cent-0001)

- **Existing coverage** · Blocked. Programmatic node starts in L01; deployment wiring and readiness are absent from that test.
- **Execution readiness** · After P1.

### [THEMIS-CENT-0002 — Two independent active Central processes](../../../../../../testing/plans/themis-test-plan.md#themis-cent-0002)

- **Existing coverage** · Blocked. H01 races services in one JVM. L01 gives two nodes distinct names in one JVM.
- **Execution readiness** · After P1 with DR-5 live infrastructure.

### [THEMIS-CENT-0003 — Graceful Central shutdown](../../../../../../testing/plans/themis-test-plan.md#themis-cent-0003)

- **Existing coverage** · Blocked. L01 calls close only in cleanup.
- **Execution readiness** · After P1; use Q5 for timing.

### [THEMIS-CENT-0004 — Abrupt termination and one-member failover](../../../../../../testing/plans/themis-test-plan.md#themis-cent-0004)

- **Existing coverage** · Blocked. H01 manually promotes and binds new in-process collaborators. No production process is restarted.
- **Execution readiness** · After P1 and supported live HA topology; Q5.

### [THEMIS-CENT-0005 — Deployed recovery and re-establishment](../../../../../../testing/plans/themis-test-plan.md#themis-cent-0005)

- **Existing coverage** · Blocked. H01 and B01 supply separate positive paths.
- **Execution readiness** · After P1/P2 and THEMIS-RECOV-0002; Q4 and Q5 apply.

### [THEMIS-VOCAB-0001 — Patient example, code identity and source correspondence](../../../../../../testing/plans/themis-test-plan.md#themis-vocab-0001)

- **Existing coverage** · Partially covered. V01/V02 prove reproducibility and internal Patient permit. Add independently traceable inventory and terminology-only negative.
- **Execution readiness** · Now for internal vocabulary; external mapping in Q2.

### [THEMIS-VOCAB-0002 — Scoped infrastructure vocabulary](../../../../../../testing/plans/themis-test-plan.md#themis-vocab-0002)

- **Existing coverage** · Blocked. V01 validates Patient content; H01 uses hand-authored repository policy; L01 uses registration/management fixtures.
- **Execution readiness** · After P2/P3.

### [THEMIS-VOCAB-0003 — Dictionary regeneration and incompatible use](../../../../../../testing/plans/themis-test-plan.md#themis-vocab-0003)

- **Existing coverage** · Partially covered. V01/V02/V03 cover source, positive parity and generic compiler failure. Extend control and runtime negatives.
- **Execution readiness** · Now.

### [THEMIS-VOCAB-0004 — Actual release content through snapshot, group and host](../../../../../../testing/plans/themis-test-plan.md#themis-vocab-0004)

- **Existing coverage** · Blocked. V02/C10/K01/H01/L01 exercise fragments, generally with different content or injected permits.
- **Execution readiness** · After P1/P2/P3 for joined case; component-level negatives may run earlier.

### [THEMIS-MODULE-0001 — Dependency and module boundaries](../../../../../../testing/plans/themis-test-plan.md#themis-module-0001)

- **Existing coverage** · Partially covered. A01–A03 and M07 are source checks. Extend dependency graph and full module conformance.
- **Execution readiness** · Now.

### [THEMIS-DIAG-0001 — Correlation and safe diagnostics](../../../../../../testing/plans/themis-test-plan.md#themis-diag-0001)

- **Existing coverage** · Not covered. K01/I01 and M05 provide narrow identity/provenance observations. No joined diagnostic check.
- **Execution readiness** · Now at component seams; repeat on supported deployment.

### [THEMIS-FLOW-0001 — Governed actual Harmonia ingress/processing/egress](../../../../../../testing/plans/themis-test-plan.md#themis-flow-0001)

- **Existing coverage** · Deferred. No executable Paradeigma or equivalent deployed scenario at the pinned commit.
- **Execution readiness** · Owning consumer and trusted fact/mapping work under DR-1/6 and BL-0010 delivery boundary.

### [THEMIS-AUDIT-0003 — Kleio authoritative capture and journal import](../../../../../../testing/plans/themis-test-plan.md#themis-audit-0003)

- **Existing coverage** · Deferred. Local journals and audit seams are THEMIS-JOURNAL-0001, THEMIS-JOURNAL-0002, THEMIS-AUDIT-0001, THEMIS-AUDIT-0002.
- **Execution readiness** · Owning Kleio increment under DR-2/4/6.

### [THEMIS-RECOV-0004 — Kybernetes halt, partition and recovery](../../../../../../testing/plans/themis-test-plan.md#themis-recov-0004)

- **Existing coverage** · Deferred. Foundation control seams and deployment restoration correspond to THEMIS-RECOV-0002, THEMIS-RECOV-0003/THEMIS-CENT-0005.
- **Execution readiness** · Owning Kybernetes increment and DR-6 control qualification/Q4.

### [THEMIS-INTEROP-0001 — Qualified cross-language participation](../../../../../../testing/plans/themis-test-plan.md#themis-interop-0001)

- **Existing coverage** · Deferred. No applicable live test.
- **Execution readiness** · Owning cross-language integration under Architecture DR-6 qualifications.

## Existing test references

These identifiers locate exact methods at the pinned source. Test counts and previously reported executions do not allocate coverage. Reuse test bodies only at the boundary their assertions establish. Existing tests without a direct scenario mapping remain available as incidental regression evidence.

| Reference | Exact Java method |
| --- | --- |
| M01 | [ThemisSecurityModelTest.policyEnvelopeRequiresExplicitNonemptyMaskAlternatives](../../../../../../../calliope/src/test/java/net/fhirfactory/harmonia/model/core/security/ThemisSecurityModelTest.java#L30) |
| M02 | [ThemisSecurityModelTest.topicMaskMatchesTheConcreteTopicVersion](../../../../../../../calliope/src/test/java/net/fhirfactory/harmonia/model/core/security/ThemisSecurityModelTest.java#L40) |
| M03 | [ThemisSecurityModelTest.constrainedBoundariesAreRetainedButNeverAdvertisedAsR1R2Supported](../../../../../../../calliope/src/test/java/net/fhirfactory/harmonia/model/core/security/ThemisSecurityModelTest.java#L53) |
| M04 | [ThemisSecurityModelTest.requestAndConcernCopyCallerCollections](../../../../../../../calliope/src/test/java/net/fhirfactory/harmonia/model/core/security/ThemisSecurityModelTest.java#L66) |
| M05 | [ThemisSecurityModelTest.permitDecisionRequiresRevisionAndSelectedRole](../../../../../../../calliope/src/test/java/net/fhirfactory/harmonia/model/core/security/ThemisSecurityModelTest.java#L82) |
| M06 | [ThemisSecurityModelTest.signedSnapshotCopiesContentAndSignatureOnBothSides](../../../../../../../calliope/src/test/java/net/fhirfactory/harmonia/model/core/security/ThemisSecurityModelTest.java#L96) |
| M07 | [CalliopePackageBoundaryTest.securityModelsUseOnlyJdkAndCalliopeDependencies](../../../../../../../calliope/src/test/java/net/fhirfactory/harmonia/model/core/CalliopePackageBoundaryTest.java#L57) |
| A01 | [ThemisApiPackageBoundaryTest.applicationContractsAreGroupedByConceptAndNotMiddlewareMechanism](../../../../../../../themis/themis-api/src/test/java/net/fhirfactory/harmonia/themis/api/ThemisApiPackageBoundaryTest.java#L30) |
| A02 | [ThemisApiPackageBoundaryTest.applicationContractsDependOnlyOnJdkAndCalliopeValues](../../../../../../../themis/themis-api/src/test/java/net/fhirfactory/harmonia/themis/api/ThemisApiPackageBoundaryTest.java#L55) |
| A03 | [ThemisApiPackageBoundaryTest.middlewareAndTechnologyContractsAreAbsentFromTheApiSourceTree](../../../../../../../themis/themis-api/src/test/java/net/fhirfactory/harmonia/themis/api/ThemisApiPackageBoundaryTest.java#L69) |
| A04 | [GovernedOperationEnforcerTest.deniesEveryNonPermitWithoutRunningTheHostAction](../../../../../../../themis/themis-api/src/test/java/net/fhirfactory/harmonia/themis/api/authorisation/GovernedOperationEnforcerTest.java#L20) |
| A05 | [GovernedOperationEnforcerTest.permitsTheHostActionOnlyAfterAllRequestMembersPermit](../../../../../../../themis/themis-api/src/test/java/net/fhirfactory/harmonia/themis/api/authorisation/GovernedOperationEnforcerTest.java#L33) |
| C01 | [ThemisPolicyCoreTest.validatorRejectsProfileCyclesAndMissingReferences](../../../../../../../themis/themis-core/src/test/java/net/fhirfactory/harmonia/themis/core/adjudication/ThemisPolicyCoreTest.java#L52) |
| C02 | [ThemisPolicyCoreTest.validatorRejectsRoleAsContainedProfileAndBlockingStrategy](../../../../../../../themis/themis-core/src/test/java/net/fhirfactory/harmonia/themis/core/adjudication/ThemisPolicyCoreTest.java#L67) |
| C03 | [ThemisPolicyCoreTest.resolverExpandsNestedOrdinaryProfilesWithoutLosingCompleteItems](../../../../../../../themis/themis-core/src/test/java/net/fhirfactory/harmonia/themis/core/adjudication/ThemisPolicyCoreTest.java#L85) |
| C04 | [ThemisPolicyCoreTest.completeConcernMustCoverEveryRequirementWithinThatConcern](../../../../../../../themis/themis-core/src/test/java/net/fhirfactory/harmonia/themis/core/adjudication/ThemisPolicyCoreTest.java#L99) |
| C05 | [ThemisPolicyCoreTest.oneCompleteConcernAndOneCompletePrivilegeMustBothMatch](../../../../../../../themis/themis-core/src/test/java/net/fhirfactory/harmonia/themis/core/adjudication/ThemisPolicyCoreTest.java#L114) |
| C06 | [ThemisPolicyCoreTest.selectedRoleCannotBorrowAnotherAvailableRolesGrant](../../../../../../../themis/themis-core/src/test/java/net/fhirfactory/harmonia/themis/core/adjudication/ThemisPolicyCoreTest.java#L123) |
| C07 | [ThemisPolicyCoreTest.unsupportedBlockingCannotBeIgnoredAlongsideAnAdditiveGrant](../../../../../../../themis/themis-core/src/test/java/net/fhirfactory/harmonia/themis/core/adjudication/ThemisPolicyCoreTest.java#L154) |
| C08 | [ThemisPolicyCoreTest.requestValidationDistinguishesVerifiedEmptyFactsFromUnavailableAndRejectsRevisionSubstitution](../../../../../../../themis/themis-core/src/test/java/net/fhirfactory/harmonia/themis/core/adjudication/ThemisPolicyCoreTest.java#L164) |
| C09 | [ThemisPolicyCoreTest.emptyGroupedRequestIsInvalidAndCannotProduceAPermit](../../../../../../../themis/themis-core/src/test/java/net/fhirfactory/harmonia/themis/core/adjudication/ThemisPolicyCoreTest.java#L184) |
| C10 | [ThemisPolicyCoreTest.groupedRequestRetainsMemberResultsAndNeverPermitsWhenOneMemberDenies](../../../../../../../themis/themis-core/src/test/java/net/fhirfactory/harmonia/themis/core/adjudication/ThemisPolicyCoreTest.java#L201) |
| C11 | [RegisteredRequestContextFactsProviderTest.providerRequiresAnExactRegisteredConceptAndFunction](../../../../../../../themis/themis-core/src/test/java/net/fhirfactory/harmonia/themis/core/context/RegisteredRequestContextFactsProviderTest.java#L24) |
| C11B | [RegisteredRequestContextFactsProviderTest.registrationCannotSilentlyReplaceAContextWithAnotherTopicVersion](../../../../../../../themis/themis-core/src/test/java/net/fhirfactory/harmonia/themis/core/context/RegisteredRequestContextFactsProviderTest.java#L42) |
| C12 | [PolicyRepositoryCodecTest.repositoryContentRoundTripsWithStableCanonicalBytes](../../../../../../../themis/themis-core/src/test/java/net/fhirfactory/harmonia/themis/core/repository/factory/PolicyRepositoryCodecTest.java#L29) |
| C13 | [PolicyRepositoryCodecTest.canonicalJsonRejectsWhitespaceDuplicateKeysAndInvalidUtf8](../../../../../../../themis/themis-core/src/test/java/net/fhirfactory/harmonia/themis/core/repository/factory/PolicyRepositoryCodecTest.java#L41) |
| C14 | [PolicyRepositoryCodecTest.numericExpansionIsBoundedBeforeLargePlainStringAllocation](../../../../../../../themis/themis-core/src/test/java/net/fhirfactory/harmonia/themis/core/repository/factory/PolicyRepositoryCodecTest.java#L52) |
| X01 | [CryptographicAuthorityTest.fullRepositorySnapshotVerifiesAndKeyRotationRetiresOldSigner](../../../../../../../themis/themis-core/src/test/java/net/fhirfactory/harmonia/themis/core/snapshot/CryptographicAuthorityTest.java#L53) |
| X02 | [CryptographicAuthorityTest.snapshotSignatureBindsRevisionAndRejectsTampering](../../../../../../../themis/themis-core/src/test/java/net/fhirfactory/harmonia/themis/core/snapshot/CryptographicAuthorityTest.java#L72) |
| X03 | [CryptographicAuthorityTest.passportVerificationChecksSignatureTimeCurrencyAndRevocation](../../../../../../../themis/themis-core/src/test/java/net/fhirfactory/harmonia/themis/core/snapshot/CryptographicAuthorityTest.java#L93) |
| X04 | [CryptographicAuthorityTest.passportRejectsClaimSubstitutionInvalidSignaturesAndRetiredKeys](../../../../../../../themis/themis-core/src/test/java/net/fhirfactory/harmonia/themis/core/snapshot/CryptographicAuthorityTest.java#L117) |
| V01 | [AuthorisationDictionaryGeneratorTest.generatedDictionaryExactlyMatchesTheGovernedDefinitionSource](../../../../../../../themis/themis-core/src/test/java/net/fhirfactory/harmonia/themis/core/vocabulary/AuthorisationDictionaryGeneratorTest.java#L54) |
| V02 | [AuthorisationDictionaryGeneratorTest.generatedAndDirectRequestsShareTheSameTrustedFactAndAdjudicationPath](../../../../../../../themis/themis-core/src/test/java/net/fhirfactory/harmonia/themis/core/vocabulary/AuthorisationDictionaryGeneratorTest.java#L71) |
| V03 | [AuthorisationDictionaryGeneratorTest.generatedHelperRejectsIncompatibleJavaTypesAtCompileTime](../../../../../../../themis/themis-core/src/test/java/net/fhirfactory/harmonia/themis/core/vocabulary/AuthorisationDictionaryGeneratorTest.java#L110) |
| I01 | [OidcJwtVerifierTest.verifierChecksIssuerAudienceSignatureExpiryAndRefreshesUnknownSigningKeys](../../../../../../../themis/themis-central/src/test/java/net/fhirfactory/harmonia/themis/central/identity/OidcJwtVerifierTest.java#L36) |
| I02 | [OidcJwtVerifierTest.verifierRejectsMalformedJsonAndDuplicateClaimKeys](../../../../../../../themis/themis-central/src/test/java/net/fhirfactory/harmonia/themis/central/identity/OidcJwtVerifierTest.java#L71) |
| B01 | [BootstrapAuthorityTest.bootstrapDisablesInOperationalModeAndRecoveryRequiresWithheldProcessing](../../../../../../../themis/themis-central/src/test/java/net/fhirfactory/harmonia/themis/central/bootstrap/BootstrapAuthorityTest.java#L71) |
| B02 | [BootstrapAuthorityTest.missingOccurrenceJournalWithholdsBootstrapAndRequestsSystemHalt](../../../../../../../themis/themis-central/src/test/java/net/fhirfactory/harmonia/themis/central/bootstrap/BootstrapAuthorityTest.java#L97) |
| J01 | [FileOccurrenceJournalTest.journalReplaysOriginalOccurrencesAfterAServiceRestart](../../../../../../../themis/themis-central/src/test/java/net/fhirfactory/harmonia/themis/central/journal/FileOccurrenceJournalTest.java#L22) |
| J02 | [FileOccurrenceJournalTest.journalFailsClosedOnTamperingAndAChangedHmacKey](../../../../../../../themis/themis-central/src/test/java/net/fhirfactory/harmonia/themis/central/journal/FileOccurrenceJournalTest.java#L37) |
| J03 | [FileOccurrenceJournalTest.journalRejectsAnIncompleteFinalWrite](../../../../../../../themis/themis-central/src/test/java/net/fhirfactory/harmonia/themis/central/journal/FileOccurrenceJournalTest.java#L52) |
| T01 | [JGroupsControlChannelTest.authenticatedEncryptedChannelsExchangeCanonicalControlMessages](../../../../../../../themis/themis-central/src/test/java/net/fhirfactory/harmonia/themis/central/distribution/JGroupsControlChannelTest.java#L34) |
| H01 | [ThemisPostgresHaLiveIT.activeActiveCentralCommitsCoherentlyAndSurvivesSynchronousStandbyPromotion](../../../../../../../themis/themis-central/src/test/java/net/fhirfactory/harmonia/themis/central/repository/ThemisPostgresHaLiveIT.java#L107) |
| K01 | [KeycloakAuthenticationLiveIT.authenticatesAgainstRealKeycloakAndRejectsWrongAudience](../../../../../../../themis/themis-central/src/test/java/net/fhirfactory/harmonia/themis/central/identity/KeycloakAuthenticationLiveIT.java#L82) |
| L01 | [ThemisCentralSatelliteLiveIT.twoActiveCentralNodesRegisterSatelliteAndPropagateRevisionAndRevocation](../../../../../../../themis/themis-central/src/test/java/net/fhirfactory/harmonia/themis/central/distribution/ThemisCentralSatelliteLiveIT.java#L109) |
| S01 | [SatelliteAuthorityStateTest.localDecisionUsesSnapshotAndRevocationHeartbeatWithoutCentralRoundTrip](../../../../../../../themis/themis-satellite/src/test/java/net/fhirfactory/harmonia/themis/satellite/authority/SatelliteAuthorityStateTest.java#L74) |
| S02 | [SatelliteAuthorityStateTest.heartbeatExpiryBlocksLocalUseAndInvalidSnapshotCannotActivate](../../../../../../../themis/themis-satellite/src/test/java/net/fhirfactory/harmonia/themis/satellite/authority/SatelliteAuthorityStateTest.java#L106) |

[bl10]: ../../../../../../backlog/BacklogItem-0010-Themis-Policy-Repository-Framework.v000.003.md#acceptance-criteria
[bl11]: ../../../../../../backlog/BacklogItem-0011-Themis-Policy-Vocabulary.v000.003.md#acceptance-criteria
[framework]: ../../../../1.1.29/001/after/passport-lifecycle/amended-drps/DRP-Authentication-Authorisation-Framework.Draft.000.010.md
[policy]: ../../../../1.1.29/001/after/passport-lifecycle/amended-drps/DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.009.md
[architecture]: ../../../../../register/1.1.29/hcrl-1.1.29-001.complete.md
[software]: ../../../../../review/software-0.0.0/hcrl-software-0.0.0-001.pending.md
[axioms]: ../../../../../../governance/architectural-axioms.md
[praxis]: ../../../../../../governance/software-development-praxis.md#6-solution-wide-candidate-submission-and-evidence
[guide]: ../../../../../../implementation/Harmonia-Implementation-Guide-Philosophy.md#5-testing-philosophy
[task]: ../../before/ai-agent-tasks/20261206T224603Z-themis-foundation-test-plan-task.md
[assessment]: ../../before/test-planning/20261206T224005Z-independent-themis-test-coverage-assessment.md
[central-node]: ../../../../../../../themis/themis-central/src/main/java/net/fhirfactory/harmonia/themis/central/distribution/JGroupsCentralNode.java#L194
[sat-agent]: ../../../../../../../themis/themis-satellite/src/main/java/net/fhirfactory/harmonia/themis/satellite/SatelliteAgent.java#L84
[sat-state]: ../../../../../../../themis/themis-satellite/src/main/java/net/fhirfactory/harmonia/themis/satellite/authority/SatelliteAuthorityState.java#L82
[jdbc]: ../../../../../../../themis/themis-central/src/main/java/net/fhirfactory/harmonia/themis/central/repository/JdbcPolicyRepositoryStore.java#L115
[passport]: ../../../../../../../themis/themis-central/src/main/java/net/fhirfactory/harmonia/themis/central/passport/PassportService.java#L110
[vocabulary]: ../../../../../../../themis/themis-api/src/main/resources/net/fhirfactory/harmonia/themis/api/vocabulary/themis-foundation-vocabulary.json
