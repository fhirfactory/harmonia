<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Candidate 004 disposition reconciliation

The pending HCRL records the operative refinements to the pinned BL-0012 000.006, Logging Draft 000.009 and Test Plan 000.006. The [row-level reconciliation][rows] maps all 37 cases and 119 vectors by their existing stable IDs. It distinguishes corrective checks, preserved regressions and carried obligations. It retains Candidate 004's independent statuses of 13 PASS and 143 UNRESOLVED as historical evidence. This documentation activity generated no new software test verdicts. All AC-1–AC-11 remain open as complete criteria. [HCRL][hcrl] · [Backlog][bl] · [Draft][draft] · [Plan][plan] · [Independent Candidate 004 baseline][baseline]

## Requirements correspondence

| Affected authority | Applicability to corrective scope | Required evidence |
| --- | --- | --- |
| DR-6, Architecture DR-4, Draft §§5.2–5.3 and LS-R12 | Remove the unsupported current field. Governed event and source IDs retain their meaning and verifiable assignment. Test wording about correlation still requires safe evidence attribution, authenticated application ACK matching and retrospective assurance correlation where specified. | Current field inventory, exact signed content, correctly signed but contextually ineligible negative, independently injected persisted and essential diagnostic negatives, and unchanged attribution through admission, storage and Retrieval. |
| DR-3B, Architecture DR-3, Draft §3.1 | Preserve the prior one disposition and one release per accepted responsibility. Normal operation remains non-repeating. Permit bounded duplicate report conveyance across recreation or restart. Replay, unavailable evidence and unknown commit do not qualify loss. | Separate ledgers or observations for receipt, attempts, terminal accounting, report emissions and restored progress. Control automatic/explicit competition and restart/replay without requiring durable exactly-once infrastructure. Use the original fixture boundaries and qualify production uncertainty. |
| DR-9, Architecture DR-2/DR-4, Draft §5.1 and LS-R11, Software DR-8 | Additive existing-store migration. Preserve historical evidence. Explicit unverified provenance for eligible unsigned historical rows. Required proof, current issuer authority and scope, contextual safety and safe failure remain operative at their respective boundaries. | Old-schema cutover and rollback, positive mixed signed/historical read, modern missing signature, tampered or mismatched proof, unknown historical eligibility, retired key, compromised key, missing historical key and restoration controls. Check status in authorised API and supported Grafana query output, with least-privilege access. |
| DR-7/DR-8 carried regressions | Preserve the verified Candidate 003 timestamp correction and the Candidate 004 credential-recovery behavior. | Microsecond storage and exact half-open bound edges. Real reader rejection and successful correction both at startup and after service starts, with correlated acceptance and commit through reader failure, and distinguish HTTP unavailable from authorised empty. |

For historical rows, use trusted migration and restore correspondence to establish membership in the pre-enforcement population. Test with a post-enforcement row whose signature is removed and an old-looking event time; it must remain a failing disclosure, regardless of the timestamp. An authorised historical response still requires demonstrable contextual safety. Restore must reconstruct compatible signed bytes and public verification context where applicable, preserve unsigned classification and continue to distinguish known compromise from normal rotation. Absence of relevant deployment evidence remains UNRESOLVED. [DR-6](../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md#dr-6) · [DR-9](../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md#dr-9)

## Acceptance criteria

| BL-0012 criterion | Corrective evidence or carried obligation |
| --- | --- |
| AC-1 | Verify the revised field inventory and preserved source attribution across the five severities. Representative deployed application/console/receiver evidence remains required. |
| AC-2 | Repeat trusted application ACK correlation and retain the complete live orderly shutdown, late/lost ACK and unconfirmed outcome obligations. |
| AC-3 | Preserve pressure, admission, no downgrade and progress. Exercise capacity during qualified loss, repetition and restoration. |
| AC-4 | Verify replay integrity and one release per accepted responsibility. Retain distributed member loss, surviving receiver, retransmission and rejoin evidence. |
| AC-5 | Verify independent ordinary and essential console safeguards and PHI-safe failure/recovery reports without the removed field. |
| AC-6 | Reverify independent structured and persisted privacy, contextual binding and authenticated evidence, including signed contextually unsafe negatives. Retain real Echo–Themis authority and native protection for both channels. |
| AC-7 | Supply reproducible exact source, an upgrade and restore runbook, traceable focused/integration results, bounded JDK 21 reactor and Guide conformance evidence. Document missing venues and unsupported conditions. |
| AC-8 | Keep Logging's store and authority distinct from Themis, Mneme/Mnemosyne, Kybernetes and Kleio. Retain observed foundational independence and System obligations. |
| AC-9 | Verify qualification, bounded report repetition, exact accounting and safe alternative-channel behavior. Keep the production witness and Kybernetes control integration explicitly open. |
| AC-10 | Verify additive migration, preservation and restore, signed writes, unchanged receipt/commit/rollback/indeterminate outcomes, same-event replay and supported HA recovery with authoritative readback. |
| AC-11 | Verify authorised historical output with unverified status and valid signed output with accurate status through normal rotation and restore. Isolate modern missing proof, invalid/mismatched proof, compromise and lack of authority. Preserve timestamp precision, credential recovery, DR-8 age qualification and required OAuth/TLS Grafana/browser and source-of-truth evidence. |

Use existing event and node identities or test-side attribution to correlate observations. Cases that link an application call, diagnostic and accepted event still require that evidence. System correlation remains in the owning assurance context. A row-level entry marked `CARRY` or `PRESERVE` preserves its original boundary and requirement. `CORRECTIVE` adds the stated check at that boundary without satisfying it. Supplemental migration, rotation and restore scenarios are evidence under existing plan IDs, with no new stable IDs allocated by this task.

[hcrl]: ../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md
[rows]: bl-0012-candidate-004-disposition-test-plan-000006.tsv
[baseline]: bl-0012-candidate-004-independent-test-plan-000006-reconciliation.tsv
[bl]: ../../../../../backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.006.md
[draft]: ../../../../offline-design/DRP-Harmonia-Logging-Architecture.Draft.000.009.md
[plan]: ../../../../../testing/plans/logging-test-plan.md
