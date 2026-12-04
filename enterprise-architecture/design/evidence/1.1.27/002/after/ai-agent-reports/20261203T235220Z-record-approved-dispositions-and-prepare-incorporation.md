Report-Produced-At: 2026-12-03T23:52:20.762751Z

Event source: architecture_review_evidence.emit_record system UTC clock immediately after completed initial Report emission; field/filename synchronization is provenance maintenance.

# Architecture 1.1.27 approved dispositions and proposed incorporation

Recorded DR-1 **ACCEPTED**, DR-2 **ACCEPTED WITH QUALIFICATIONS** and
DR-3 **ACCEPTED WITH QUALIFICATIONS** in the pending review. The approved
scope consists of the five-file ArchUnit retirement and the exact two-path
retained-input correction, with the observed zero-test outcome and the
frozen 1.1.25 publications preserved. DR-3 covers the two reviewed historical
Task issuance and filename-prefix uncertainties. The current instruction's
unavailable issuance time is recorded separately.
[Issued dispositions](../../before/ai-agent-tasks/unresolved-record-approved-dispositions-and-prepare-incorporation.md) ·
[Exact reviewed preimage](../../before/disposition-recording/hcrl.before-approved-dispositions.md.gz) ·
[Updated pending HCRL](../../../../../review/1.1.27/hcrl-1.1.27-002.pending.md)

## Read-only preflight outcome

The release authority reports Architecture `1.1.26` with previous release
`1.1.25`. The accepted Continuum at `dc30cfbc` has tree
`787ca1cc5c7fb5658ccebdf7c17335a5b41b74d9`. Delivery HEAD
`32e4acc318a7fbe8bbc2da4ea1389e7eeec450df` matches the recorded
`718fc278` preimages for all five amendment files. Both approved patches
passed `git apply --check --whitespace=error` against their current inputs.
The retained DR-5 input SHA-256 is
`1690ca87200db65d2254acfb5af68b7b960fb044934682b6ed89eb77ce9c5e40`.
The governed Maven suite still has no tracked sources. The zero-test result
and canonical, Exchange and navigation passes come from the pinned
predecessor-reconciliation evidence. The SHA-256 of the decompressed reviewed
HCRL preimage is `9132694d08854cf99978e6acd224a81aace3d0589a5bc9ea2167960ff0594be4`.
[Accepted baseline](../../../../../register/1.1.26/hcrl-1.1.26-001.complete.md) ·
[Predecessor validation](../predecessor-reconciliation/validation-results.json)

## Proposed incorporation and closure actions

1. **Obtain separate incorporation authority.** Recheck the accepted release,
   delivery source, patch hashes and protected paths. Verify the approved
   source preimages and the apply-once status of DR-5. Stop for source drift,
   ambiguity or a changed material result and return it to the Solution
   Architect. [Architecture Review Praxis §4](../../../../../../governance/architecture-review-praxis.md#4-apply-the-authorised-scope)
2. **Apply the exact reviewed patches in order.** Run the checked apply
   invocation from the repository root, then the corresponding apply after
   confirming the preflight. The first patch touches `AGENTS.md`,
   `enterprise-architecture/governance/README.md`, `README.md`,
   `docs/getting-started/build.md` and `docs/operations/verification-runbook.md`.
   Its SHA-256 is `0688f79f99750bef2c8afcec6c8d9cab91052e201f290152ecf43b03ece14254`.
   The second patch changes only the `retainedAt` value in the existing
   Topic and TopicMask DataObjects `9e2ffa9b4a1d4422a33c2a4bbcfc86ef` and
   `bb489157a6bf48be926c5a601bb0a6c3`. Its SHA-256 is
   `f29779bd8b8b0000442d5413293b157c84de4446239b5031980364f534a49418`.
   [ArchUnit retirement patch](../proposed-archunit-retirement.patch) ·
   [Exact DR-5 locator patch](../../../../1.1.28/001/after/01-retained-topic-input-locator.patch)

   ```bash
   retirement_patch=enterprise-architecture/design/evidence/1.1.27/002/after/proposed-archunit-retirement.patch
   locator_patch=enterprise-architecture/design/evidence/1.1.28/001/after/01-retained-topic-input-locator.patch
   git apply --check --whitespace=error "$retirement_patch" "$locator_patch" &&
       git apply --whitespace=error "$retirement_patch" "$locator_patch"
   ```

3. **Verify scope and the resulting architecture.** Check the seven source
   paths against the composed patch result and preserve the accepted
   invariants and retained input digest. Run the maintained canonical
   validator and link checks. Use an isolated copy of the verified source
   for generated Manifest and Exchange outputs, with explicit scratch
   destinations and reproduction checks. Confirm 6,563 element identities,
   9,427 relationship records and 1,304 authored Views and preserve navigation.
   Record the ArchUnit outcome as zero tests and **UNRESOLVED** under the
   accepted, bounded qualification. Preserve existing strict transport
   qualifications and the prior accepted transport evidence at their
   recorded standing. [Architecture Review Praxis §5](../../../../../../governance/architecture-review-praxis.md#5-report-and-verify-the-incorporated-result)
4. **Apply the single release increment under explicit allocation authority.**
   Use `python3 -B enterprise-architecture/tooling/architecture_release.py bump --expect 1.1.26`
   once. Verify `version: 1.1.27` and `previous_version: 1.1.26`.
   Preserve the existing frozen 1.1.25 Exchange, reader and narrative
   publications and check their exact bytes. Keep any generated verification
   outputs in scratch or iteration evidence. Recheck correspondence using the
   actual resulting release metadata. [Architecture Release Policy](../../../../../../governance/architecture-release-policy.md)
5. **Present the exact incorporated result for Solution Architect confirmation.**
   Record the applied scope, checks, frozen-publication evidence, actual
   Git state and temporal qualifications. Obtain explicit treatment of the
   current Task's unavailable issuance time if it remains unavailable.
   Register `design/register/1.1.27/hcrl-1.1.27-002.complete.md` only after
   exact-result confirmation and separate closure authority. Commit, push
   and merge require their own applicable authority. Once accepted, pin the
   resulting 1.1.27 state for the separate 1.1.28 review. [Architecture Review Praxis §6](../../../../../../governance/architecture-review-praxis.md#6-confirm-and-complete-the-transition)

The three frozen 1.1.25 publication Git tree IDs at preflight are
`3d287ff1ac71388a0860de8225eb71098ef0b882` for the accepted Archi Exchange,
`2d305e39fbb4357726bcc20922c1bc5bc0d5c930` for Manifest and reader, and
`3310554e230df12690e597ba65b43197b11eef18` for the narrative. The existing
Continuum Manifest blob is `3b587877a47c8f66db906d1061ec8f3216bfd3af`.
This activity ends with the pending review and its evidence. The two patches,
release increment and registration are proposed actions.
