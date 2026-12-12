<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Architecture 1.1.28/001 incorporation proposal

**Standing** · Prepared for Solution Architect review. Committed Architecture
1.1.27 is the accepted predecessor at `b9f93574f73d0758f56917a648de3e8c0c51ad0e`,
tree `cfb628721fb91d9bf338241e9c114c0d83a37291`. The exact DR-8 and DR-9 patch
hunks match that tree. The review source overlay uses the historical Final.003
bytes pinned by DR-8 at their original location in an isolated copy. The candidate
Exchange therefore carries current 1.1.27 metadata and has SHA-256
`17d0c4c9d9c5e5ae20333fc1656267a45f7596de99eac7ebbc4fbf9ed0f588bd`.
[Registered predecessor][predecessor] · [Validation][validation]

## Proposed HCRL dispositions

| Matter | Proposed treatment |
| --- | --- |
| DR-5 and DR-10 predecessor gate | Record the verified committed 1.1.27/002 result and discharge the DR-5 application obligation through its existing placement in 1.1.27. The two exact locator edits and the retained digest match the closure evidence. |
| DR-8 retained source | Authorise a scoped locator adjustment. Retain the exact reviewed Final.003 bytes from `46a08484e5c824b870fecda59b943ba37a241e2b` at the evidence path specified below. Point the seven new `retainedAt` values there. Preserve their `source`, selectors, digest, authority and the original bindings. The live design file and its separately accepted Software HCRL 010 addendum retain their bytes. |
| DR-8 and DR-9 scope | Record zero mechanical patch deviations in the replay. Carry forward the seven definitions, two association names and descriptions, eight retirements, exact Praxis amendment and all prior semantic dispositions and deferrals. The proposed source-locator adjustment is a separate decision about exact input correspondence. |
| DR-10 Archi transport | Record actual import, native save and no-edit export PASS. Keep strict transport **FAIL**, proposed as **qualified / unresolved** for this candidate. The accepted 1.1.25 paired comparison and exact correspondence with the prior 1.1.28 raw findings establish zero previously uncharacterised differences. Obtain the Solution Architect's inspection of the native model and reader for the exact candidate. |
| DR-10 verification | Carry the 1.1.27 retirement of the named ArchUnit suite and its qualified historical zero-test outcome. Record 52 focused tooling tests PASS, the broader suite TIMEOUT and the inherited focused identity diagnostic test FAIL. Propose accepting the bounded verification with the direct canonical, graph, documentation and transport evidence and the identical 1.1.27 control failure. |
| DR-7 and DR-10 provenance | Accept the recovered original system events below as a supplement to the preserved historical Task records and dispositions. Confirm whether to record this supplement as explicit treatment of the five still-flagged layout records. |

The source-integrity failure is at
`enterprise-architecture/design/offline-design/DRP-Topic-and-TopicMask.Final.003.md`.
DR-8 pins SHA-256
`3902908dbffec9b35c15f3d31bf05b9b3a3e885dabecc71780c51fe4d9886043`.
The committed file hashes to
`d53dcfdc2cc13671dc4d349087d51d4f268f1a0770fbbacc28bb958de766c276`.
Its only difference is the 57-line implementation reconciliation addendum
from `33e365ba09d462a9cb9ac6220953e2e361afeab0`. The addendum is accepted for
Software HCRL 010 and the original bytes remain independently recoverable.
The candidate's seven new source-provenance rows require an authorised retained
locator that resolves to the pinned bytes.
[Exact difference](final-003-addendum.diff) · [Software HCRL 010 DR-6][software]

### Recovered historical Task events

The source is the original Codex system `response_item` for each operative user
instruction. The retained wording matched exactly, with only outer code fences
or surrounding whitespace excluded. Later transcript imports were excluded.
The recorded original filenames and qualifications remain review history.

| Retained Task | Task-Issued-At | Corresponding UTC filename prefix | System rollout |
| --- | --- | --- | --- |
| `unresolved-topic-topicmask-continuum-reconciliation.md` | `2026-11-24T05:33:51.976Z` | `20261124T053351Z-` | `01a20bf6-73d7-7022-ba10-d4d6196249d1` |
| `unresolved-revised-dr-6-disposition.md` | `2026-11-24T05:49:29.029Z` | `20261124T054929Z-` | `01a20bf6-73d7-7022-ba10-d4d6196249d1` |
| `unresolved-complete-disposition-record.md` | `2026-11-24T06:24:10.800Z` | `20261124T062410Z-` | `01a20bf6-73d7-7022-ba10-d4d6196249d1` |
| `unresolved-final-governance-readiness.md` | `2026-11-24T06:28:12.007Z` | `20261124T062812Z-` | `01a20bf6-73d7-7022-ba10-d4d6196249d1` |
| `unresolved-architecture-predecessor-reconciliation.md` | `2026-12-03T23:36:04.791Z` | `20261203T233604Z-` | `01a23e1f-413e-7330-9bff-b61f64e01db4` |

## Exact incorporation actions after authorisation

1. Reconfirm the committed predecessor, its seven source postimages and root
   release `1.1.27` / `1.1.26`. Verify the approved [DR-8 ADD][add] and [DR-9
   Praxis amendment][praxis] against the SHA-256 values in the replay evidence.
   Check both with `git apply --check --whitespace=error-all` and confirm every
   preimage against the [validation inventory][validation]. DR-5's application
   is already accounted for by the predecessor.
2. On approval of the locator adjustment, materialise the pinned Git blob from
   `46a08484e5c824b870fecda59b943ba37a241e2b:enterprise-architecture/design/offline-design/DRP-Topic-and-TopicMask.Final.003.md`
   at `enterprise-architecture/design/evidence/1.1.28/001/before/accepted-input/DRP-Topic-and-TopicMask.Final.003.md`.
   Verify its exact DR-8 SHA-256 before use. Apply the reviewed DR-8 then DR-9
   patches and amend only the seven new Final.003 `retainedAt` values to the
   new evidence locator, in the seven DR-8 files in the inventory. Verify that
   every resulting canonical and governance postimage corresponds to the
   approved patch plus that exact locator adjustment. Verify both the retained
   and current design digests and preserve historical evidence and references.
3. Rerun canonical, binding, graph, View, navigation, link, Exchange and
   reader/narrative checks on the actual source. Generate the actual candidate
   into explicit evidence-local paths. Compare to the reviewed result and
   record any differences from the approved locator adjustment. Apply the
   approved treatment of strict transport and test outcomes to the exact result.
   Retain the Solution Architect's inspection and actual-result confirmation.
4. Before authorised allocation or publication, preflight the three target
   destinations for differing existing bytes and verify the 19 frozen 1.1.25
   publication files. Allocate the one patch with
   `python3 -B enterprise-architecture/tooling/architecture_release.py bump --expect 1.1.27`.
   Verify `1.1.28` / `1.1.27`, regenerate the root Manifest and issue the
   governed `continuum` and `continuum-rad` publications for the authorised
   release. Check Exchange and documentation freshness and exact reviewed
   correspondence. Destinations are `enterprise-architecture/design/archimate/published/1.1.28/`,
   `enterprise-architecture/documentation/continuum-manifest/published/1.1.28/`
   and `enterprise-architecture/documentation/continuum-rad/published/1.1.28/`.
5. Register `design/register/1.1.28/hcrl-1.1.28-001.complete.md` only after
   mandatory checks and exact-result confirmation under Review Praxis §6.
   Retain the pending history and accepted qualifications. Any Git transition
   requires separate explicit authority.

## Review artifacts

- [Combined DR-8/DR-9 patch](canonical-and-praxis.patch). The two original
  accepted patches are concatenated exactly in order. To reproduce the isolated
  review output, stage their postimages against the pinned predecessor and use
  the pinned historical Final.003 blob at its original path only in that copy.
- [Candidate Exchange](Harmonia-Architecture.candidate.xml.gz) and
  [Archi review archive](archi-review.tar.gz). The latter contains the exact
  native model, returned XML, raw comparison and execution reports.
- [Review documentation archive](review-documents.tar.gz) contains the generated
  reader, catalogue, Manifest and narrative source. Extract alongside this
  proposal. Inflate the candidate Exchange to `reader/Harmonia-Architecture.xml`
  to enable the reader index's Exchange link. The root Manifest's relative
  source links are intended for `enterprise-architecture/continuum/MANIFEST.md`
  in the isolated candidate tree.
- [Validation results][validation] and [architecture test logs](architecture-test-logs.tar.gz).

[predecessor]: ../../../../../register/1.1.27/hcrl-1.1.27-002.complete.md
[software]: ../../../../../register/software-0.1.0/hcrl-software-0.1.0-010.complete.md#dr-6
[add]: ../final-003-incorporation.proposed.patch
[praxis]: ../software-development-praxis-pre-1-0-0.proposed.patch
[validation]: validation-results.json
