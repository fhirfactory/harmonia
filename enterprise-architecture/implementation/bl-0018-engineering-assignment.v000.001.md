<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0018 · Generalised release governance evidence tooling · Assignment 000.001

**Draft for Solution Architect review.** The [instruction](../design/evidence/1.1.53/001/before/ai-agent-tasks/unresolved-confirmation-publication.md) authorises preparation only. This draft neither issues an implementation Task nor allocates a release.

## Decision requested

Approve the scope below and confirm the executing agent and evidence boundary before work starts. Propose a separately attributable BL-0018 assignment in the existing Harmonia Software development iteration [software-0.0.4/001](../design/review/software-0.0.4/hcrl-software-0.0.4-001.pending.md#dr-3). Its current BL-0016 scope requires explicit approval to add this work. Preserve that item's candidate, decisions and gates. Its predecessor and release standing remain open. Do not infer acceptance of software-0.0.3 or allocate a tooling release. If another boundary is directed, use the explicitly confirmed key and iteration.

The [agreed sequence](../design/review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md#planning-baseline) places this assignment before BL-0017 Increment 001. That increment and all production work remain separate.

## Governing inputs and baseline

Apply [BL-0018 000.001](../backlog/BacklogItem-0018-Governed-Evidence-Targets.v000.001.md) AC-1 through AC-6 and all eleven [Paradeigma DR-4 qualifications](../design/review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md#dr-4). [Architecture 1.1.52](../design/register/1.1.52/hcrl-1.1.52-001.complete.md) establishes the closed target set, independent standing and common obligations, retained by [current 1.1.53](../design/register/1.1.53/hcrl-1.1.53-001.complete.md). Follow [Governance](../governance/architecture-governance.md#software-development-specialisation), [Review Praxis](../governance/architecture-review-praxis.md), [Provenance](../governance/architecture-change-provenance.md), [Software Development Praxis](../governance/software-development-praxis.md) and the [Implementation Guide](Harmonia-Implementation-Guide-Philosophy.md). AX-04 and AX-17 reserve authority to governance. AX-08 and AX-14 require attributable evidence and distinct release standings.

| Reviewed input | SHA-256 |
| --- | --- |
| [BacklogItem-0018-Governed-Evidence-Targets.v000.001.md](../backlog/BacklogItem-0018-Governed-Evidence-Targets.v000.001.md) | `9ef4fc51772c743a0be0571fd7d11bb6a450d7435444c8e06f59c85f6c04ab5d` |
| [architecture_review_evidence.py](../tooling/architecture_review_evidence.py) | `ef062f719615f3b9b4472e8f67ecbec441db032f66ebef00ad79f57c34d307eb` |
| [test_architecture_review_evidence.py](../tooling/tests/test_architecture_review_evidence.py) | `7d0a103787b8ca3e4733bf71c4b5debedc4af1d89f5a7c8328cbda692600c3e7` |
| [README.md](../tooling/README.md) | `b8855fb9647a7b676ae7b875495c06d91ec30c0a91b2999a657e4fabdf3544ae` |
| [architecture_release.py](../tooling/architecture_release.py) | `110cd9cf1c2b7a4a7e490b66c380144ed7518177ba561aab20bade47ce8b118d` |

The [1.1.53 test inventory](../design/evidence/1.1.53/001/after/closure/test-coverage.txt) includes the 24 existing evidence tests among 105 passing tooling tests in each environment. These are baseline observations only. At issue, record the authorised agent, exact integrated source and dependency standing, applicable predecessor disposition, existing work and permissions. Check the hashes above and reassess actual drift before editing. No Git state was inspected for this draft.

## Bounded execution after separate authorisation

Change only the maintained evidence utility including help, its test file and the relevant tooling README passages. Keep the version parser read-only. Check direct callers. The maintained test module loads the utility directly and exercises its CLI. The separate legacy scripts tree is outside scope. Apply pre-0.1.0 replacement freedom within those files while retaining expressly required public behaviour and historical evidence. No retrospective processing.

1. Extend the existing classifier with a closed enumeration and explicit operation permissions. Reuse `architecture_release.version_parts` on the numeric portion. Preserve the complete exact key for all paths. Keep existing API contracts including string results for current callers, CLI arguments, JSON fields and exit semantics.
2. Validate key, positive iteration of at least three digits and operation before consuming operation inputs or mutating files. In particular, the current CLI evaluates `args.content.read_text()` before `emit_record` validates the boundary. Test rejection with unavailable input. Preserve the existing early preparation guard and exact Task and delta locations.
3. Reuse common discovery, link handling, emission and validation. Update help and examples for the three streams. Preserve exclusive creation, event attribution, UTC prefixes and PASS/0, FAIL/1 and UNRESOLVED/2. Evidence checks cannot confer acceptance.

| Full target key | Discover pending or complete, check iteration, emit Task or Report | ArchiMate review preparation |
| --- | --- | --- |
| `X.Y.Z` | Allow | Allow under existing controls |
| `software-X.Y.Z` | Allow | Reject before input reads |
| `paradeigma-X.Y.Z` | Allow | Reject before input reads |

Reject all other target kinds and unsupported combinations. No plugins, external capability configuration, new lifecycle commands, publication or release machinery changes, migration, dependency replacement or production changes. Keep Git operations, branch transitions, release actions, deployment and downstream execution outside this assignment.

## Verification and handback

Use disposable repositories for test writes. Run focused tests before and after the change, then the full maintained tooling suite from the repository root with bounded execution.

```sh
timeout 120s python3 -B -m unittest discover -s enterprise-architecture/tooling/tests -p 'test_architecture_review_evidence.py' -v
make -C enterprise-architecture/tooling test
```

* **AC-1 and AC-2.** Exercise API and CLI with the three 1.2.3 keys at 001. Verify independent pending and completed discovery, missing sibling isolation, event round trips, offsets, fractional times, exclusive writes, roles, links, missing sides and unresolved or inconsistent prefixes.
* **AC-3 through AC-5.** Apply the backlog rejection matrix, including mixed case, malformed versions, traversal, wrong boundaries and unavailable inputs. Assert the rejection reason and compare file inventories and bytes. Check sibling iterations, historical records, publication inventories and root release authority. Retain Architecture preparation success and overwrite refusal. Inspect direct caller compatibility.
* **AC-6.** Preserve the issued Task, exact candidate and attributable Implementation Report in the confirmed iteration. Map results to every criterion. Record commands, environment, actual scope, before/after evidence, failures, attribution and outstanding obligations. Include independent review of positive, negative, regression and isolation proof. Apply [System Test Plan 000.006](../testing/plans/system-test-plan.md) and Praxis §6 integrated regression, integration and conformance gates before acceptance submission. Disclose any missing or incomplete required checks for explicit disposition. Tooling success alone cannot satisfy wider gates.

Submit the attributable result through the pending HCRL. Stop at review. Neither earlier temporal exceptions nor the Paradeigma planning exception transfers to this assignment.
