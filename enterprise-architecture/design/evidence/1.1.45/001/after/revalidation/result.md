# 1.1.45/001 · Exact governance result for confirmation

**Revalidated against [completed Architecture 1.1.44/001](../../../../../register/1.1.44/hcrl-1.1.44-001.complete.md).**
The [four accepted decisions](../../../../../review/1.1.45/hcrl-1.1.45-001.pending.md)
stand. The [exact patch](../governance.patch) is unchanged at SHA-256
`b2bd5405f67e8d629d86261e43126405da6fa8350209854294a7d109b19c6f1c`.
It remains a proposal for application. Live governance still applies.

## Correspondence and impact

The released working tree establishes the predecessor. Git HEAD remains
7aa6808758c71f74383a5aed5e46ce344b3ba990. Of ten originally recorded authority
inputs, only the release JSON changed. [Checks](checks.json) identify the
actual predecessor, final specifications and all four before/result hashes.
In a separate directory the patch applied and reversed with zero fuzz,
reproducing the exact proposed and original byte hashes. All four boundary
links resolve. [24 evidence-tool tests](evidence-tests.txt) passed against
the isolated proposal. These tests exercise provenance machinery. The
[scenario review](../review.md) assesses policy meaning.

* Software Development Praxis §§2, 4, 6–8 separates active review availability
  from preservation at formal release. The accepted implementation commit,
  completed software HCRL and verified immutable tag remain necessary.
* Architecture Change Provenance preserves formal records and dispositions.
  AGENTS.md and Test Identification keep independent verification, current
  evidence availability and exact run attribution consistent with that boundary.
* [BL-0015 000.002](../../../../../../backlog/BacklogItem-0015-Kleio-Initial-Implementation.v000.002.md)
  retains its formal records and separate assignment requirement. The
  [Kleio plan](../../../../../../testing/plans/kleio-test-plan.md) requires
  per-run evidence from 0.0.3. Proposed §2 explicitly governs duration while
  leaving capture and attribution intact. Keep evidence needed for each
  release claim, including reused observations. The 298 vectors, independent
  witnesses, K12/K13 and unresolved software event times are unaffected.
* The rule concerns software engineering material only. Preserve 1.1.44
  architecture evidence, previously released software, operational audit
  evidence, IU history and security restrictions. No disposal authority follows.

No conflict or patch revision was found. The exact result is ready for
Solution Architect confirmation and separate authority to apply and close
the governance-only transition from 1.1.44 to 1.1.45. Recheck the predecessor
and all four hashes on application. No live incorporation, allocation,
publication, software execution or Git transition was performed for 1.1.45.
