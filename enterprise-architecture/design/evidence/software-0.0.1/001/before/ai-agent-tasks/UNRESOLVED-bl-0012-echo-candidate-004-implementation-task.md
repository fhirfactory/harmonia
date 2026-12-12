Task-Issued-At: UNRESOLVED

Event source: The operative user assignment entered this agent interaction, but an attributable system timestamp for that event with an unambiguous UTC offset is unavailable in the retained interaction context. The supplied local date/time does not establish a UTC offset; no timestamp or filename prefix has been inferred.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Assignment — BL-0012 Echo Candidate 004

## 1. Authority and objective

The operative assignment authorises the bounded corrective implementation defined by:

- `enterprise-architecture/design/evidence/software-0.0.1/001/after/bl-0012-echo-authority-clarification-corrective-instruction.md`
- Accepted Software HCRL `software-0.0.1/001`, including DR-6 contextual identifier safety (ACCEPTED) and DR-3B permanent-loss confirmation (ACCEPTED WITH QUALIFICATION).
- Accepted Architecture `1.1.41`.

The HCRL remains pending. Candidate 003 is not accepted. This task does not authorise software acceptance, HCRL completion, deployment, staging, commit, merge, tag or push.

## 2. Baseline and entry findings

- Repository HEAD: `074dc04a120a5bff83d166931df834b02f3f028b`.
- Candidate 003 patch SHA-256: `6516cd521af4860a4e09b468e6b09c6451569128a654f524b18dbc7be003d635`; `git apply --reverse --check` succeeded against the current worktree.
- The current worktree contains Candidate 003 Echo changes and additional pre-existing changes outside Echo. Preserve all prior evidence and unrelated work; do not reset or discard it.
- Read and apply: root `AGENTS.md` in full, `.junie/guidelines.md`, Software Development Praxis, Architecture Review Praxis, Architecture Governance, Architecture Change Provenance, Harmonia Implementation Guide, Architecture 1.1.41 completed HCRL, Software HCRL `software-0.0.1/001` DR-3B and DR-6, BL-0012 revision `000.006`, Logging Draft `000.009` §§5.1–5.3, Logging Test Plan revision `000.006`, the final Candidate 004 corrective instruction, and the related DR-8 Retrieval implementation instruction.
- Applicable principles and guardrails include AX-06, AX-07, AX-10, AX-14, AX-15, AX-17 and Invariant 7. Preserve existing Themis, PostgreSQL, JGroups and Logging responsibilities; do not add a trust authority, clinical-identity lookup, new persistence infrastructure, policy vocabulary or runtime boundary.

## 3. Bounded work

1. Correct C3.2 reader credential rejection and recovery through the existing bounded recovery loop. Prove reader login before starting optional viewer services, preserve essential persistence/receipt, and distinguish unavailable storage from an authorised empty result.
2. Correct C3.3 contextual identifier handling through persisted retrieval. Bind event and origin to the existing provisioned Satellite Ed25519 provenance, preserve that proof through Central admission, persistence and replay, and fail closed for absent or invalid stored proof. Do not infer safety from UUID representation.
3. Correct C3.4 automatic/explicit permanent-loss convergence so one accepted responsibility can produce at most one terminal report and one capacity release. Retain ownership on unresolved evidence or reporting failure; do not invent a production evidence source.
4. Preserve Candidate 003 C3.1 timestamp precision and both half-open query-bound corrections.
5. Add focused regressions, execute the focused regression selection and full applicable JDK 21 Maven verification under bounded waits, reconcile all 37 cases and 119 vectors against Test Plan `000.006`, and retain a distinct Candidate 004 result for independent review.

## 4. Constraints and unresolved dependencies

- Do not perform a deployed database migration. Updating the schema definition for new installations does not establish authority to alter an existing deployment; identify any required existing-store migration and its owner as an explicit dependency.
- The production permanent-loss evidence source and deployable verifier remain unresolved under DR-3B. Fixture evidence proves only behavior under its stipulated facts.
- Preserve live Echo/Themis/Grafana, secured multi-host JGroups, PostgreSQL HA/controller, and integrated System assurance obligations where those boundaries are not actually executed.
- Do not edit the pending HCRL to claim acceptance or close decisions. Preserve prior candidate patches, reviews, reports, matrices and the C3.1 result.

## 5. Governing verification and deliverables

Run the focused regressions required by the corrective instruction and `mvn -B verify` from the repository root on JDK 21, plus the separately applicable Echo LiveITs/conformance checks where supported. Record exact commands, environment, outcomes, test scope and limitations; distinguish PASS, FAIL, TIMEOUT, STALLED and UNRESOLVED. Retain a Candidate 004 implementation inventory, updated 37-case/119-vector reconciliation, verification evidence and corresponding Report under this existing Software HCRL iteration. Return the candidate for independent review without accepting or completing it.