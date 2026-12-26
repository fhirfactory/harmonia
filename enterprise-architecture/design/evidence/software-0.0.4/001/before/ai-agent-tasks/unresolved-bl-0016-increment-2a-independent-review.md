Task-Issued-At: UNRESOLVED

Event source: Instruction-entry timestamp unavailable; SA treatment required

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

User instruction to Codex in this interaction at Harmonia HEAD `7b5073e505461dc4eb7ab3a1b560ed18fd5da037` plus working candidate, software-0.0.4/001. [Backlog source](../../../../../../backlog/BacklogItem-0016-Mechane-Foundation.v000.005.md). Original wording follows.

# BL-0016 — Increment 2A Independent Implementation Review

Perform an independent implementation and verification review of the complete Increment 2A candidate, including the original and supplementary Calliope foundation capabilities.

## 1. Governing baselines

- Architecture 1.1.50.
- BL-0016 Backlog revision 000.005.
- Engineering Design Note revision 000.005.
- Calliope Test Plan revision 000.005.
- System Test Plan revision 000.006.
- Junie implementation Task revision 000.004.
- Pending HCRL software-0.0.4/001, including DR-8 and DR-9.

## 2. Implementation review

Review the complete candidate against the agreed semantic, structural and behavioural requirements for:

- ProtectedResource and ProtectedResourceTimeoutException.
- OperationalState and OperationalStatusEnum.
- Heartbeat, HeartbeatSnapshot and HeartbeatStatusEnum.
- ConfigurationObject.
- ConfigurationFile.
- SolutionOwner.
- SoftwareComponentConfigurationFile.
- HarmoniaEnvironmentProperties.

Examine production source and test implementations independently. Do not rely solely on Junie's reported results.

Pay particular attention to:

- Concurrency, resource ownership and interruption semantics.
- Mutable versus immutable model boundaries.
- Preservation of Topic semantics.
- Configuration declaration extensibility.
- Strict environmental property parsing.
- Mandatory versus optional String retrieval.
- Absence of sensitive property values in exceptions, causes, suppressed exceptions and diagnostic output.
- JDK-only environmental property utility dependencies.
- Semantic JavaDoc completeness.
- Absence of premature configuration management or infrastructure-specific behaviour.

## 3. Independent verification

Independently execute the applicable focused Calliope verification.

Assess all 76 active Increment 2A test vectors individually against the implementation and executed evidence.

Verify the preservation of previously accepted Increment 1 capabilities and the original Increment 2A implementation.

Verify candidate inventory hashes and correspondence between reviewed source, executed tests and packaged artefacts.

## 4. Reactor timeout investigation

Investigate the reported 600-second full reactor timeout in module 53 of 61, kleio-persistence.

Determine, to the extent supported by evidence:

- The specific execution phase and operation responsible.
- Whether the timeout is reproducible.
- Whether it is attributable to Increment 2A, an existing Kleio issue, environmental conditions or the execution time budget.
- Whether an extended or separately controlled verification execution can establish a complete reactor result.

Do not repeatedly execute the same bounded reactor command without investigating the cause of the timeout.

Preserve the original timeout evidence. Do not modify production source to resolve unrelated defects.

## 5. Governance and outstanding obligations

Retain all outstanding DR-8 and System Test obligations, including:

- K01–K11.
- Kybernetes CP-1–3.
- THEMIS-RECOV-0004.
- LOGGING-SYSTEM-0002.
- Carried Kleio witnesses.

Identify any provenance exceptions requiring explicit Solution Architect disposition, including the unresolved original Task timestamp.

Do not fabricate or retrospectively infer an issuance timestamp.

## 6. Review outcome

Produce an independent review Report containing:

- Candidate identity and inventory.
- Individual dispositions for all 76 active test vectors.
- Independently executed verification results.
- Reactor timeout investigation findings.
- Identified defects and deficiencies, classified by severity.
- Outstanding verification and provenance qualifications.
- A recommendation of ACCEPT, ACCEPT WITH QUALIFICATIONS or REJECT.
- A separate recommendation concerning readiness to commence Increment 2B.

Distinguish incremental engineering readiness from integrated software release acceptance.

Submit the findings for Solution Architect consideration.

Do not record acceptance, close the HCRL, allocate a software release, modify production source, commence Increment 2B, commit, push or perform Git branch transitions.
