<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Architecture 1.1.41/001 exact-candidate confirmation

**Standing** · Prepared for Solution Architect confirmation under
[Architecture Review Praxis §6][praxis]. The [HCRL][hcrl] remains
pending against accepted Architecture 1.1.40. The eight recorded
dispositions establish the authorised application scope.

## Exact candidate

| Object | Reproducible identity |
| --- | --- |
| Originating Git commit | `131240d49d6782917bb6b639db694c255d66b1d9` |
| Applied ten-file source set SHA-256 | `535a63540414e6b007acc4e2a1ebe5f0ba8622cfb908e378b6933f0ebe05b09f` |
| Pending HCRL SHA-256 | `34d9cc4117af9b32b9f8d3563752682f53e05bbdf13c23bf9408d204ffc92fac` |
| Review Open Exchange SHA-256 using the 1.1.40 annotation | `e62768fecae94d72dd44b9e46c4a9f0c78eb6a2efb3d8fdf0aef097ff84fc430` |

Recover each predecessor path from the originating commit. Apply the
[reviewed RAD and Invariant 7 patch][rad], [reviewed roadmap patch][roadmap]
and [approved historical notice patch][notices] in a separate
work directory. Use the [applied-source inventory][inventory] to
check exact file bytes. Reproduce the source-set digest by sorting
repository-relative paths, writing each path followed by a tab, the
lowercase file SHA-256 and a newline, then hashing the UTF-8 result.
The HCRL and generated outputs have independent pins.

The [verification record][verification] contains all eight disposition
rows, the exact projection digest and per-file hashes for the five
Continuum and twelve narrative RAD artifacts. Fresh scratch generation
under 1.1.40 matched the previous candidate outputs byte-for-byte.
Projection validation preserved 6,563 elements, 9,427 relationships and
1,304 Views. The canonical link check passed. The applied bytes
correspond to the authorised four element bodies, Invariant 7,
Software Delivery Roadmap and ten historical notices. All four original
historical files are recoverable byte-for-byte by removing the notices,
and all 18 successor references match and resolve.

## Qualification and remaining gates

DR-6 accepts the bounded evidence with the original instruction-entry
times and filename prefixes preserved as unresolved. The preparation
and application Task records remain as recorded. The current
confirmation-preparation Task also lacks an attributable instruction-entry
time and retains an unresolved prefix. The existing information-naming
and source-property qualifications retain their standing. The
[confirmation preparation Report][report] records verification scope
and limits.

The 1.1.41 release-labelled publication and registration checks follow
explicit final confirmation and release authorisation. Before those
actions, recheck the candidate pins, accepted predecessor and immutable
publication destinations under the [closure preparation][closure].
Native Archi structural review is conditional on material organisation
or navigation change. No such change was detected in this candidate.
Native round-trip, PDF compilation and runtime conformance were outside
the executed scratch checks. The software HCRL remains independently
pending.

## Proposed Solution Architect statement

> I confirm that pending HCRL `1.1.41/001`, SHA-256
> `34d9cc4117af9b32b9f8d3563752682f53e05bbdf13c23bf9408d204ffc92fac`,
> accurately records both the authorised changes in all eight
> dispositions and the actual incorporated result identified by the
> applied-source set SHA-256
> `535a63540414e6b007acc4e2a1ebe5f0ba8622cfb908e378b6933f0ebe05b09f`.
> Carry forward DR-6’s unresolved original timestamps and filename
> prefixes and record the confirmation-preparation timestamp limitation
> as unresolved. I authorise the single Architecture patch allocation
> from 1.1.40 to 1.1.41, governed publication and its verification, and
> registration of HCRL `1.1.41/001` as complete once the closure checks
> pass. Git actions require separate explicit authorisation.

This is proposed wording for an attributable Solution Architect decision.
The confirmation record has yet to be supplied.

[hcrl]: ../../../../review/1.1.41/hcrl-1.1.41-001.pending.md
[praxis]: ../../../../../governance/architecture-review-praxis.md#6-confirm-and-complete-the-transition
[inventory]: logging-applied-source-inventory.json
[rad]: logging-rad-and-invariant7.patch
[roadmap]: logging-roadmap.patch
[notices]: logging-historical-supersession-applied.patch
[verification]: logging-exact-candidate-verification.json
[report]: ai-agent-reports/20261209T070852Z-logging-exact-candidate-confirmation-report.md
[closure]: logging-closure-preparation.md
