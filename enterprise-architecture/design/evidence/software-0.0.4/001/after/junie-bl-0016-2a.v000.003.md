<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Junie implementation Task · BL-0016 Increment 2A · Calliope only

**Revision 000.003 · UNISSUED · Solution Architect review only.** This supplement
extends the [returned 000.002 assignment](junie-bl-0016-2a.v000.002.md).
The earlier issuance covers revision 000.002 only. Before execution obtain explicit issuance
identifying the reviewed backlog scope and [DR-9 decisions](../../../../review/software-0.0.4/hcrl-software-0.0.4-001.pending.md#dr-9).
Preserve the [scope instruction](../before/ai-agent-tasks/unresolved-bl-0016-2a-supplement.md).

## Base and authority

Use `fhirfactory/harmonia`, branch `feature/BL-0016-Mechane-Foundation`, commit
`7b5073e505461dc4eb7ab3a1b560ed18fd5da037`. This is also the accepted Increment 1 candidate
(**ACCEPT WITH QUALIFICATIONS**, [software HCRL DR-1](../../../../review/software-0.0.4/hcrl-software-0.0.4-001.pending.md#dr-1)).
Verify the base and working changes at entry. Preserve Increment 1, pending review edits,
evidence, progress records and unrelated work. Stop for conflicting changes or base drift.

Apply [registered Architecture 1.1.50/001](../../../../register/1.1.50/hcrl-1.1.50-001.complete.md)
DR-1, DR-3, DR-6.02 and DR-9, the reviewed supplement to [BL-0016 000.004](../../../../../backlog/BacklogItem-0016-Mechane-Foundation.v000.004.md),
[Design Note 000.004](../../../../../implementation/bl-0016-increment-2-design-note.v000.004.md)
2A sections and [Calliope Test Plan 000.004](../../../../../testing/plans/calliope-test-plan.v000.004.md).

The commit alone omits the returned 2A work. Verify all 14 source and test files
against the [candidate inventory](calliope-increment-2a-candidate-inventory.md).
Keep them and the [Test Report](calliope-increment-2a-test-report.md) intact.
Retain the original ProtectedResource, operational state, ConfigurationObject and
heartbeat contracts in full. Add only the following Calliope production types
and their tests. No changes to existing effective configuration or consumers.

## Supplementary assignment

1. In `net.fhirfactory.harmonia.model.configuration` implement the Design Note's
   supplied declaration table exactly. Provide three extensible classes.
   SoftwareComponentConfigurationFile extends ConfigurationFile directly.
   SolutionOwner stands alone. Include public no-arg construction, private
   fields, conventional accessors and semantic class and field JavaDoc.
   Keep mutable inputs independent of immutable effective snapshots. Preserve
   declaration version, opaque checksum and both Topics without a universal RDN.
2. In `net.fhirfactory.harmonia.frameworks.configuration` implement JDK-only
   HarmoniaEnvironmentProperties per the reviewed environmental access table.
   Normalise names independently of locale. Support mandatory and explicit-default
   optional String, Boolean, Integer and type-safe Enum reads. Distinguish absence,
   empty input, invalid values and failed access. Protect values and defaults from
   logging, generated diagnostics and exception chains.
3. Leave SHA-256 canonicalisation, calculation and verification for ConfigurationLoader
   and authenticity and authorisation for future Themis integration. No specialised
   component files, ConfigurationLoader or ConfigurationManager, XML binding,
   signature verification, file overrides, runtime identity resolution, HA,
   replication, Kubernetes or other infrastructure behaviour, dynamic change or
   reconciliation.

Keep Calliope runtime-independent and native/core packages unchanged. No identifier migration, codec, CDI, realised component,
scheduler, watchdog, correlation engine, provider, service, transport, loader or deployment work.
Apply the [Implementation Guide](../../../../../implementation/Harmonia-Implementation-Guide-Philosophy.md)
including semantic JavaDoc for ownership, failures and interruption, adverse tests and the 500-line rule.

## Verification, evidence and stop

- During development use Java 21, focused Calliope and affected consumer checks, and full reactor
  compilation where appropriate. Run all 73 proposed 2A vectors (26 PR, 4 OS, 2 CO, 13 HB, 8 CF, 20 ENV) under the plan's
  bounded harness. Inspect dependency tree, signatures, bytecode and packaged classes.
  Run strict JavaDoc checks. Use synthetic environment probes and report only safe outcomes.
  Avoid repeated unrelated live suites.
- Review DR-6's 480 s and 580 s TIMEOUTs before retry. Track per-module progress
  with bounded inactivity monitoring and capture reactor and test diagnostics before
  termination. Do not repeat an unchanged timed-out invocation or infer a result.
- Before formal submission apply [DR-8](../../../../review/software-0.0.4/hcrl-software-0.0.4-001.pending.md#dr-8)
  and all applicable integrated gates. Run bounded `mvn -B -ntp clean verify` on the exact candidate,
  including live integration suites, solution regression and applicable architecture and Guide checks.
  Compare existing core, native model and affected consumers with the preserved baseline.
  Retain composed runtime and Paradeigma obligations at their System gates.
- Under [Software Development Praxis](../../../../../governance/software-development-praxis.md)
  use `enterprise-architecture/design/evidence/software-0.0.4/001/`. Preserve actual issuance in
  `before/ai-agent-tasks/`, Report in `after/ai-agent-reports/` and results under `after/`.
  Use attributable events and UTC prefixes, preserving unavailable times explicitly.
  Use distinct supplementary inventory, test results, Report and working outputs.
  Map reviewed supplementary criteria (proposed AC-19/20), AC-6 value coverage,
  AC-11 and vector IDs to exact sources, effective configuration,
  commands, environment, observed results, skips, gaps and conformance in evidence and pending HCRL.
  Escalate missing authority or verification. Distinguish FAIL, TIMEOUT, STALLED and UNRESOLVED.
- Return the combined 2A candidate for independent verification and Solution Architect review and stop before 2B. No self-acceptance, release,
  publication, deployment, Git transition or Kleio/predecessor resolution.
