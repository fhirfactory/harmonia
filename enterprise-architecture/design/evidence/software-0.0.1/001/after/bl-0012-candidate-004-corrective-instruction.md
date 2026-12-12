<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0012 Echo corrective instruction following Candidate 004

**Standing · Final text for Solution Architect review. Separate assignment required.** This document records the bounded scope of a proposed Junie assignment. It authorises no implementation commencement, database operation or deployment. Candidate 004 remains unaccepted. [Operative dispositions][task] · [Pending HCRL][hcrl]

## Entry and scope

The target is `software-0.0.1/001` under Architecture 1.1.41. The accepted software predecessor is `software-0.0.0` at `d323b610416e2218f30c72c403d62b2490c2fa51`. The corrective starting point is the exact retained Candidate 004 at base `074dc04a120a5bff83d166931df834b02f3f028b`, with [Candidate 003 patch][c3] SHA-256 `6516cd521af4860a4e09b468e6b09c6451569128a654f524b18dbc7be003d635` and [Candidate 004 delta][c4] SHA-256 `10d348ff4e293153110a9a039118435a99a072de07d62598a90072e60871a6fb`. Confirm current candidate correspondence against the [integrity record][integrity], preserve prior work and retain a distinct reproducible result.

Upon separate issuance, the existing [Junie entry checkpoint][entry] applies before implementation work. It covers AGENTS.md, applicable Junie/domain rules, governance, Software Development Praxis, the Implementation Guide, Architecture 1.1.41, Draft 000.009, BL-0012 000.006, Test Plan 000.006 and the HCRL dispositions. Preserve the checkpoint's attributable readings, reuse assessment, conflicts and verification plan. The [independent review][review] and [architecture assessment][assessment] establish the starting findings and evidence limits. Junie retains engineering discretion within the contracts below.

## DR-6 · Current LogEvent representation

Remove `correlationId` from the current construction, console and essential diagnostics, normal transport and canonical signing representation, persistence writes, Retrieval response and Grafana-facing contract wherever it carries the unsupported field. Preserve application ACK matching and replay integrity with existing governed event and source identities. Post hoc linking and diagnosis belong to assurance. A historical field may remain within restricted original storage or signature verification only as required to preserve existing evidence. Keep it out of current diagnostic use and all current disclosure projections. Add no substitute correlation field, service or policy mechanism.

Verify the retained identifiers and their assignments at source, independent console and Satellite boundaries, Central acceptance and persisted Retrieval. The governed factory assigns an event identity. The authorised deployment binds technical source identity to its node and signing identity. Require attributable permitted referent and diagnostic use. An authenticated source and intact bytes supply distinct evidence from contextual safety. Themis and DR-8 remain necessary for governed operations and disclosure. Include a correctly signed synthetic ineligible or unbound identifier and independently introduced persisted-record negatives. Keep the failure response and diagnostic output PHI-safe.

## DR-3B · Qualified loss and bounded reporting

Keep a single terminal disposition and a single logical capacity release per accepted responsibility, with one logical PHI-safe loss report during normal operation. Automatic and explicit confirmation converge with each other and with retry and commit. Repeat or stale observations cannot multiply outcomes or permits. Bounded duplicate conveyance of a previously qualified report across service recreation or restart is permissible. It grants no authority for another terminal action or release. Define the bounded behavior using existing lifecycle, reporting and replay machinery. Demonstrate suppression under repeated replay, recreation and restart inputs, including continued pressure and recovery, and show that startup or a replay by itself cannot regenerate an ongoing stream of loss reports. If a required bound cannot be demonstrated within the accepted guarantees, refer that gap to the Solution Architect.

Preserve acceptance, pending work, confirmed rollback, indeterminate attempt, commit and confirmed loss as distinct. Only attributable evidence of unrecoverable failure and absent feasible recovery for the exact accepted responsibility and applicable attempts supports a loss claim. Keep a failed, unavailable or incomplete witness unresolved and preserve ownership and feasible recovery. Use controlled positive and negative witnesses. The authoritative production loss-evidence source and deployable verifier remain **UNRESOLVED**. Essential Logging availability, bounded pressure and safe recovery take precedence over duplicate-free report transport across process lifetimes. Dedicated durable exactly-once machinery, mandatory pre-ACK durability and new persistence infrastructure are outside scope. Kybernetes retains system-wide control.

## DR-9 · Existing schema, historical reads and signing authority

Within the existing Logging store, prepare an additive migration and a database-owner runbook. Preserve existing rows, original signed material, restore evidence and least-privilege reader and writer boundaries. Provide a demonstrated cutover and rollback, with a safe transition for pre-existing rows and an enforcement boundary for new writes. Document mixed-version constraints or a coordinated cutover. Verify retry, repeat migration and restoration on controlled fixtures. A future application to a deployed database requires its actual database-owner and deployment authorisation. Destructive DDL or a competing storage service is outside scope.

The existing Retrieval PEP shall distinguish these observations.

| Stored evidence | Required behavior |
| --- | --- |
| Attributably historical unsigned row | Return only under the existing Themis permit, effective scope, PHI and contextual checks. Explicitly present unverified cryptographic provenance in the API and supported viewing path. Keep the original row and its status through restoration. |
| Valid signed row with an authorised verification context | Verify the exact signed representation. Preserve the public verification material needed after ordinary rotation. Return the approved current projection with accurate verification status. |
| Missing proof on a post-enforcement row, invalid or mismatched proof, uncertain historical eligibility, or unverifiable or compromised signing authority | Apply existing safe disclosure-failure behavior. No reclassification into the unsigned historical result, unsafe partial release or apparent successful empty result. Preserve evidence and disposition where authoritative treatment is unavailable. |

Base historical eligibility on attributable migration and restore correspondence. Absence of a signature, a record timestamp alone, or an untrusted marker is insufficient. No fabricated signature, retrospective verification claim or validation over rewritten bytes. Verify older signed content in its original representation or an exact reproducible version of it, distinctly from projecting the current correlation-free representation. If original bytes or contextual assignment cannot be established, retain the row and apply the failure contract. Use only the existing deployment trust responsibility to retain and select historical public verification material. Ordinary retirement may leave an authorised key usable for historical verification. Compromise and missing authority have separate handling. Restoring a verification key cannot restore signing or current authorisation authority. If the scope needs new trust, a new policy system, or disclosure without required contextual validation, return the affected matter for Architecture-level adjudication.

## Verification and return

Keep the independently verified Candidate 003 microsecond and half-open bound behavior. Preserve Candidate 004 recovery from initially rejected and subsequently invalidated reader credentials without essential Logging restart, and distinct authorised-empty and storage-unavailable results. Verify modern and historical signature outcomes, actual old-schema upgrade and readback, restored verification status, key rotation and compromise negatives, preservation of signed legacy proof with no legacy correlation disclosure, and bounded report behavior with correct capacity accounting. Use independent required observations for source, storage, authority, API and browser. Associate controlled witnesses with their limited facts.

Reconcile all 37 cases and 119 vectors in [Test Plan 000.006][plan] against the [disposition reconciliation][reconciliation]. Retain exact candidate, commands, environment, outcomes and limitations. Run applicable focused, JDK 21 root `mvn -B verify`, isolated Echo Retrieval and HA integration, and conformance checks under bounded execution. Preserve missing venue outcomes explicitly. A reactor result supplies only the evidence actually exercised.

Keep open production witness authority, database-owner cutover, historical trust and restore material, deployed Echo–Themis binding, signed scope changes and negatives, secured multi-host JGroups, supported PostgreSQL HA and authoritative readback, Grafana OAuth/TLS/browser and retained-row age, authentic `software-0.0.0` policy artifact, and `LOGGING-SYSTEM-0001` with real ingress/processing/egress. `LOGGING-SYSTEM-0002` and `LOGGING-SYSTEM-0003` remain with Kybernetes and Kleio in their owning increments. Return the exact resulting candidate, iteration Task/Report, test evidence and remaining dependencies for Solution Architect review. No software acceptance, HCRL completion, release allocation, deployment or repository transition belongs to this corrective scope.

[task]: ../before/ai-agent-tasks/UNRESOLVED-bl-0012-candidate-004-dispositions-and-corrective-instruction-task.md
[hcrl]: ../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md
[c3]: bl-0012-candidate-003.patch
[c4]: bl-0012-candidate-004-independent-delta-from-003.patch
[integrity]: bl-0012-candidate-004-independent-integrity.tsv
[entry]: ../before/ai-agent-tasks/unresolved-bl-0012-junie-guardrails-entry-task.md
[review]: ai-agent-reports/20261211T024210Z-bl-0012-candidate-004-independent-review-report.md
[assessment]: ai-agent-reports/20261211T024506Z-bl-0012-candidate-004-architecture-and-recovery-assessment.md
[plan]: ../../../../../testing/plans/logging-test-plan.md
[reconciliation]: bl-0012-candidate-004-disposition-reconciliation.md
