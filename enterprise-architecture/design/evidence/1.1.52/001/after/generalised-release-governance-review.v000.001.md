<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Architecture 1.1.52/001 · Generalised release governance · Review guide 000.001

**For individual Solution Architect adjudication.** The [pending HCRL](../../../../review/1.1.52/hcrl-1.1.52-001.pending.md) owns the decisions. The [eight exact comparisons](../../../paradeigma-0.1.0/001/after/bl-0017-governance-amendments.v000.001.md) remain the proposed wording. Line references below refer to that immutable review input. This guide adds one explicit clarification for adjudication, identified under DR-1. No amendments applied.

## DR-1 · Which release does a decision govern?

Today the numeric Architecture identity and integrated Harmonia Software identity have governed paths. The existing rule that every software candidate represents the integrated solution leaves no distinct scope for accepting a simulation release. [Paradeigma DR-2 and DR-3](../../../../review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md#dr-2) establish the intended direction. This decision concerns its expression in common governance.

**Option A · Generalise the existing lifecycle.** Recommend the Architecture Governance comparison (lines 30–89), Release Policy (91–120), Review Praxis (122–171) and Software Development Praxis §2 (232–289) for identities and scope. DR-2 governs dependency preservation and DR-3 governs operation and closure, including tag verification.

| Exact key | What the HCRL decides | Distinct treatment |
| --- | --- | --- |
| X.Y.Z | Architecture and normative governance | Numeric history, root authority, Architecture allocation and publication |
| software-X.Y.Z | Integrated Harmonia Software regardless of changed modules | Existing software/vX.Y.Z release tag and Harmonia pre-1.0.0 coherence rules |
| paradeigma-X.Y.Z | Complete declared simulation and verification delivery, packaging and identified inputs | Proposed paradeigma-X.Y.Z tag, production isolation and explicit dependency standing |

Retain strict numeric grammar and exact lowercase prefixes. Resolve paths by full key. Keep a single review, Task/Report, HCRL and confirmation model. The two implementation streams share one development praxis and apply compatibility classifications separately. Keep one Backlog source. No component build identifier creates a release. Preserve historical identities, original evidence and qualification scope.

Establish each predecessor within its own stream. An initial release requires explicit Solution Architect treatment. A mixed change identifies its linked transitions and allocates each identity once. Ordinary implementation closure cannot allocate or publish Architecture. An accepted normative change receives the applicable single patch. Equal numeric versions confer no shared authority. AX-14 protects distinct meanings and AX-17 reserves decisions where authority is missing.

**Clarification submitted with Option A.** The unchanged Software Development Praxis §6 submission bullet starts with “Exact accepted predecessor and candidate source”. To make §2 work at first submission, propose replacing that opening with “Exact accepted predecessor in the applicable stream, or the explicit Solution Architect first-release disposition where there is none, and exact candidate source”. Retain all subsequent source and verification requirements. This additional wording is outside the eight comparison hashes. If adopted, reconcile it in a separately identified candidate before application. No first release is accepted here.

**Option B · Return the text for revision.** Retain the agreed independent stream direction and identify the wording to correct. Current normative target support stays unchanged pending a reviewed replacement. No software-key alias, second lifecycle or extension of the planning exception follows.

**Review checks.** For equal version numbers require three distinct evidence paths and independent predecessors. A first Paradeigma submission cannot inherit a software predecessor. A production correction and harness update retain separate candidates and review outcomes. A shared repository, passing integration test or component version cannot change any other target's standing.

## Remaining decisions in register order

| Decision | Exact review locus | Question reserved for individual adjudication |
| --- | --- | --- |
| DR-2 · Preservation and independent acceptance | Change Provenance lines 173–230 and Software Development Praxis preservation boundary 290–317 | Must the relying release preserve retrievable exact source, build, configuration and evidence even if an unaccepted dependency is subsequently replaced, rejected or abandoned? Preserve standing separately. A digest alone cannot restore missing material. Retain existing limits on unrelated pre-release material. |
| DR-3 · Verification, dispatch and closure | Software Development Praxis 318–393, HCRL template 395–419, root AGENTS 421–481 and docs/AGENTS 483 onward | Retain applicable component, solution-wide, System, security, conformance and isolation obligations for the exact scope. Require explicit treatment of incomplete evidence, one-iteration advancement, exact-result confirmation and immutable tag correspondence. Keep Architecture publication exclusive. Reserve evidence tooling for BL-0018. |
| DR-4 · Temporal provenance | [Original Task](../before/ai-agent-tasks/unresolved-bl-0017-dr-4-evidence-targets.md) and [current Task](../before/ai-agent-tasks/unresolved-planning-readiness-and-governance-review.md) | Two Architecture Task records cover two distinct issuance events. Their entry times and prefixes remain unresolved. Obtain authoritative times or explicit bounded treatment before closure. No Paradeigma exception transfers. |
| DR-5 · Bounded Minutiae | HCRL group control | Decide only source correspondence, target availability checks, relative links and formal Task/Report handling. Preserve the separate temporal and substantive matters. |

AX-08 and AX-15 require traceable evidence and explicit uncertainty. AX-18 preserves each dependency owner's authority. Keep retention, acceptance, publication and deployment distinct.

## Release boundary

The [root authority](../../../../../../architecture-release.json) remains 1.1.50. [1.1.51/001](../../../../review/1.1.51/hcrl-1.1.51-001.pending.md) is separate pending work. Preparation can proceed. Before application re-establish the immediate predecessor and compare the actual source to all reviewed inputs. If the single patch rule cannot produce 1.1.52, seek explicit disposition. No skipped version, target allocation, normative application or tooling change follows from this review.
