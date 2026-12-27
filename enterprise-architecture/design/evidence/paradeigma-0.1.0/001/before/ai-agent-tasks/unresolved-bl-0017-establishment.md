<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

Task-Issued-At: UNRESOLVED

Event source: The interaction supplies no attributable instruction-entry timestamp for either direction below. Both times and the filename prefix require Solution Architect treatment. No inferred timestamp.

# BL-0017 establishment · Codex · paradeigma-0.1.0/001

Solution Architect instructions in order. Planning creates [BL-0017 revision 000.001](../../../../../../backlog/BacklogItem-0017-Paradeigma-Mesh-Network-Test-Bed.v000.001.md). The branch clarification supersedes prospective creation. [Pending HCRL](../../../../../../design/review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md).

~~~~~
````
# Solution Architect Direction — BL-0017 Establishment

## 1. Assignment

Prepare the backlog item, implementation plan, test plan and release governance arrangements for:

**BL-0017 — Paradeigma 0.1.0: Mesh Network Test Bed**

This is a planning and governance assignment only. Implementation and Git operations require subsequent authorisation.

## 2. Release and governance

Establish Paradeigma as an independently governed release stream within the existing Harmonia repository.

Approved identifiers:

- Backlog Item: `BL-0017`
- Release: `paradeigma-0.1.0`
- HCRL: `paradeigma-0.1.0/001`
- Intended branch: `feature/BL-0017-Paradeigma-0.1.0`
- Intended release tag: `paradeigma-0.1.0`

The intended branch will originate from `feature/BL-0016-Mechane-Foundation` following explicit Solution Architect authorisation of the source baseline commit and branch creation.

Paradeigma acceptance is independent of Harmonia production software and architecture release acceptance.

Apply normal backlog, implementation, verification and acceptance governance to BL-0017.

The branch-scoped BL-0016 engineering dispensation does not extend to BL-0017.

Review existing governance mechanisms and identify any changes necessary to accommodate the independent Paradeigma release stream. Submit substantive governance changes for Solution Architect approval.

## 3. Architectural purpose

Extend the existing Paradeigma project to provide a reusable, configurable Mesh Network Test Bed exercising the actual Harmonia Mechane framework.

Preserve the existing Paradeigma architectural invariants:

- Paradeigma depends on production Harmonia.
- Production Harmonia never depends on Paradeigma.
- No simulation-specific flags or behaviour in production code.
- Fault injection through legitimate architectural seams.
- Existing clinical simulation modules remain outside this assignment's scope.

Review the existing Paradeigma documentation and Maven structure before preparing the design.

## 4. Approved module structure

Establish the following proposed structure in the implementation plan:

```
paradeigma/
└── paradeigma-mesh-network-test-bed/
    ├── pom.xml
    ├── paradeigma-mesh-common/
    ├── paradeigma-mesh-participant-java/
    ├── paradeigma-mesh-participant-python/
    ├── paradeigma-mesh-bridge/
    ├── paradeigma-mesh-conductor/
    ├── deployment/
    ├── scenarios/
    └── docs/
```

The Python participant remains a native Python project.

The Java Test Conductor is a standalone CLI application, external to the system under test. It must not require a functioning Mechane Mesh to operate.

Use ordinary operating-system process invocation for Docker Compose orchestration. Do not introduce a Docker Java SDK.

## 5. Deployment design

Docker Compose is the deployment technology for Paradeigma 0.1.0.

The authoritative deployment configuration defines the topology. Docker Compose files are generated deployment artefacts.

The initial representative topology comprises:

- Eight Java participant ProcessingPlants.
- Two native Python participants.
- Three MeshBridge ProcessingPlants.
- Six mandatory Mesh communications domains.
- Eighteen GossipRouter instances.

Participant and Bridge populations must be configurable rather than hard-coded.

Use reusable participant implementations, independently configured identities, credentials, communication relationships and workload profiles.

The Java participant inherits ProcessingPlant.

The Python participant consumes the actual native Python Mesh implementation.

The test Bridge inherits the production MeshBridge implementation and introduces only Paradeigma-specific test-control capabilities.

Establish separate Docker networks for:

1. Mechane Mesh communications.
2. Independent test management and observation.

Functional workload traffic must traverse the actual Mechane Mesh.

Test management communications must not depend on the Mesh under test.

## 6. Configuration separation

Maintain three distinct configuration concerns:

- Deployment configuration: topology, participants, identities, credentials and network arrangements.
- Workload configuration: communication patterns, interaction types, frequency, payload sizes, concurrency and timeouts.
- Scenario configuration: execution duration, fault scheduling, recovery observation and acceptance criteria.

Prepare explicit configuration contracts and validation requirements.

Do not introduce a new configuration framework where existing mechanisms are suitable.

## 7. Workload generation

Participants autonomously generate and receive functional traffic.

The Test Conductor does not direct individual functional exchanges.

Exercise RMI, MESSAGE and NOTIFICATION interactions, alongside observation of actual framework Heartbeat behaviour.

Support all six communications domains and Java-to-Java, Java-to-Python, Python-to-Java and Python-to-Python interactions.

Use simple echo-style synthetic functional semantics.

Acknowledged interactions return the original Test Operation Identifier and payload checksum.

Use independent recorded random seeds for participant workload generation and fault scheduling.

Reproducibility applies to generated workloads and fault schedules, not the inherently nondeterministic ordering of distributed execution.

Do not introduce application retries that conceal transport failures.

## 8. Evidence and observation

Establish three independent evidence sources:

1. Participant functional observations.
2. Actual framework observations.
3. External Test Conductor observations.

Every synthetic functional interaction carries a unique Test Operation Identifier independent of the Mesh Parcel Identifier.

Retain sufficient evidence to distinguish intended operations, submission, transport acceptance, remote dispatch, completion, timeout, rejection, expiry, duplication, late completion and uncertain remote outcomes.

Use JSON Lines (JSONL) with a shared Java/Python evidence schema.

Use UTC timestamps and monotonic elapsed-time measurements for local durations.

Persist evidence to mounted volumes so that abrupt container termination does not destroy previously persisted observations.

Raw evidence is authoritative. Reports and summaries are derived, regenerable artefacts.

Do not introduce a database, distributed messaging framework or external monitoring stack solely for this test bed.

Observe framework operational-state assessments independently of actual functional outcomes.

Measure external resource consumption, connectivity, membership, routing eligibility, authentication, recovery and terminal resource release.

## 9. Fault injection and recovery

Support two fault categories in Paradeigma 0.1.0.

### Category A — Individual Repeater resource failure

Use the Paradeigma-specific MeshBridge inheritor and independent test-control interface to abruptly interrupt and subsequently restore a selected GossipRouter resource.

Leave the Bridge JVM and its other resources operational.

Do not substitute an orderly Repeater lifecycle stop for unexpected resource failure.

The framework must discover the failure through its own mechanisms.

Investigate whether the existing production resource ownership boundaries permit this.

If they do not, identify the limitation and submit it for Solution Architect direction. Do not introduce production simulation flags, unauthorised resource-access mechanisms or production changes.

### Category B — Complete MeshBridge failure

Abruptly terminate a selected MeshBridge container without graceful shutdown.

Restart the container after the configured outage interval.

Preserve configured Role identities and credentials while allowing normal generation of new runtime Instance identities.

### Recovery responsibility

Paradeigma restores infrastructure availability.

Mechane is responsible for detecting failures, reporting degraded operation, reconnecting channels, re-establishing membership, restoring routing eligibility and reassessing operational state.

Paradeigma must not assist distributed recovery through explicit reconnection, discovery refresh, stale-association removal or operational-state manipulation.

Network partition, latency and packet-loss injection remain future capabilities.

## 10. Implementation increments

Prepare the implementation and verification plans using the following approved sequence.

### Increment 001 — Structural and deployment foundation

- Module structure.
- Configuration contracts.
- Configurable topology.
- Docker Compose generation.
- Configuration and deployment-generation verification.

### Increment 002 — Functional participants and test Bridge

- Java participant.
- Native Python participant.
- Paradeigma-specific MeshBridge inheritor.
- Container build and deployment arrangements.
- Live authenticated communication verification.

### Increment 003 — Workload and evidence

- Autonomous workload generation.
- Synthetic functional interaction contracts.
- Independent sender and receiver evidence.
- Framework observation.
- Persistent structured evidence capture.

### Increment 004 — Test Conductor and fault injection

- Deployment orchestration.
- Scenario execution.
- Reproducible fault scheduling.
- Individual Repeater failure and restoration.
- Complete Bridge failure and restoration.
- Independent external observation.

### Increment 005 — Evidence analysis and reporting

- Evidence validation and correlation.
- Functional outcome classification.
- Recovery and convergence assessment.
- Resource consumption analysis.
- Regenerable reports, summaries and time-series charts.

### Increment 006 — Integrated test-bed verification

- Representative ten-participant, three-Bridge deployment.
- Short-duration integrated verification.
- Verification of both fault categories.
- Verification of evidence completeness and analytical correctness.
- Verification of terminal cleanup.
- Independent Paradeigma acceptance recommendation.

Each increment requires focused verification and Solution Architect review before progression.

## 11. Subsequent sustained resilience testing

The following tests are the intended first operational use of the accepted Paradeigma 0.1.0 release.

They are not substitutes for verification of the test bed itself.

### Phase A

- Five-minute initial stabilisation.
- Forty-five-minute sustained fault-injection period.
- Random individual Repeater failures every 120–180 seconds.
- Random outage duration of 10–60 seconds.
- At least five minutes of final recovery observation.

### Phase B

- Fresh deployment.
- Five-minute initial stabilisation.
- Forty-five-minute sustained fault-injection period.
- Random complete MeshBridge failures every 120–180 seconds.
- Random outage duration of 10–60 seconds.
- At least five minutes of final recovery observation.

Maintain continuous functional workload during both phases.

Retain adverse observations and continue execution despite individual failures where practicable.

Do not introduce overlapping intentional infrastructure outages in these initial scenarios.

The sustained tests will be separately authorised after Paradeigma acceptance.

Their results will inform consolidated engineering acceptance of Mechane Mesh Original Increments 1 and 2 under BL-0016, including reassessment of Q14, Q15-A, Q15-B, Q15-C, Q18 and Q19.

Do not treat successful Paradeigma verification as successful Mechane resilience verification.

## 12. Required planning deliverables

Prepare, in accordance with existing repository governance conventions:

- BL-0017 backlog item.
- Paradeigma 0.1.0 design definition.
- Incremental implementation plan.
- Test plan with traceable acceptance criteria.
- Release governance and provenance arrangements.
- Proposed branch-establishment procedure.
- Dependency and implementation-risk assessment.

Identify the exact Harmonia baseline required by Paradeigma.

Identify outstanding dependencies, including any production framework capability that remains unavailable or insufficiently observable.

Distinguish production framework obligations from Paradeigma test-support responsibilities.

Submit any unresolved design decisions individually for Solution Architect consideration.

## 13. Restrictions

Do not commence implementation.

Do not modify production Mechane code.

Do not commence BL-0016 Original Increment 3.

Do not record consolidated acceptance of Mechane Mesh.

Do not alter the existing staged snapshot.

No staging, commit, push, merge, tag or branch transition is authorised.

Submit the planning artefacts and recommendations for Solution Architect review.
````
The Solution Architect has already established the BL-0017 feature branch. Verify the current branch, originating commit, working-tree status and inherited source baseline. Record these in the BL-0017 provenance documentation.

Do not perform further Git operations.

Proceed with the planning and governance assignment. The BL-0016 engineering dispensation does not apply to this branch.
~~~~~

## Solution Architect follow-up on target support

~~~~~
Authorise the bounded planning exception

Authorised under AGENTS.md §1.5.

This bounded exception applies exclusively to BL-0017 planning Task/Report provenance and the pending HCRL `paradeigma-0.1.0/001`.

Retain normal provenance and evidence requirements, using documented manual verification where existing tooling does not support the Paradeigma release identifier.

Include the formal establishment of the independent Paradeigma release stream, together with necessary governance and evidence-tooling changes, as explicit decisions for Solution Architect review.

This exception does not authorise implementation, release acceptance, permanent governance changes or tooling modifications.
~~~~~
