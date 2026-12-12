Report-Produced-At: 2026-12-03T23:44:30.290491Z

Event source: architecture_review_evidence.emit_record system UTC clock immediately after completed initial Report emission; field/filename synchronization is provenance maintenance.

# Architecture 1.1.27 predecessor reconciliation

Prepared proposed dispositions for DR-1 through DR-3 in the existing pending
review. Architecture 1.1.26 remains the accepted release. The 1.1.27 transition
requires acceptance and incorporation of the exact bounded amendment before
the resulting tree becomes an accepted predecessor.
[Issued task](../../before/ai-agent-tasks/unresolved-architecture-predecessor-reconciliation.md) ·
[1.1.27/002](../../../../../review/1.1.27/hcrl-1.1.27-002.pending.md) ·
[Accepted 1.1.26](../../../../../register/1.1.26/hcrl-1.1.26-001.complete.md)

## Exact replay

Accepted Architecture 1.1.26 is anchored by the release authority and
Continuum tree at Git `dc30cfbc`. Replay uses the current delivery source
`32e4acc3`; the five ArchUnit amendment preimages byte-match the reviewed
`718fc278` checkpoint. The exact five-file patch applied without deviation
or whitespace errors. The current delivery source still has the two
missing retained-input locators. The exact 1.1.28 DR-5 patch applied once
on the isolated 1.1.27 path, and its retained input matches the governed
digest. Topic and TopicMask definitions remain the 1.1.26 definitions. The
only Continuum differences from the accepted tree after repair are the two
branch source-provenance filename spellings and the generated 1.1.26
Manifest heading. This establishes bounded source correspondence while
preserving the active branch's historical source identities.
[Exact retirement patch](../proposed-archunit-retirement.patch) ·
[DR-5 and order](../../../../../review/1.1.28/hcrl-1.1.28-001.pending.md#dr-10)

## Verification and proposed disposition

Canonical, navigation, Exchange schema and references, deterministic
reprojection and local links passed. The first Manifest check reported the
frozen 1.1.25 heading as stale under the candidate's 1.1.26 release input.
Candidate-local regeneration changed only that heading and the fresh check
passed. All 9,427 relationship records and 1,304 authored View records
match the exact retained 1.1.25 transport input. Reuse that evidence for
the governance and locator-only transition and obtain explicit confirmation
of the proposed frozen-publication treatment. The existing checkout evidence
records zero ArchUnit tests on the same HEAD, and the governed suite source
path is absent. The pre-retirement gate remains **UNRESOLVED** and requires
explicit treatment in this review. The original and current Task issuance
times and filename prefixes remain unresolved under DR-3.
[Validation results](../predecessor-reconciliation/validation-results.json) ·
[1.1.25 qualification](../../../../../register/1.1.25/hcrl-1.1.25-001.complete.md#dr-5)

The proposed resolution is to accept the five-file scope, allocate the
exact DR-5 repair to this transition, and disposition the verification,
publication and temporal limits. Obtain the separate incorporation and
release authority and exact-result confirmation before registering 1.1.27.
AX-05, AX-13 and AX-17 preserve the underlying invariants and the standing
of the proposed verification change. Architecture release and software
delivery remain at their accepted states.
