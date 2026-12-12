Task-Issued-At: 2026-12-04T00:52:22.142Z

Event source: Codex system rollout 01a23e6e-e291-7302-a2c0-38c2c9cc4aac, user response_item carrying the operative Solution Architect instruction

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Task — Record the approved Final.003 source-integrity correction

The Solution Architect issued this follow-up to the [pending HCRL 1.1.28/001](../../../../../review/1.1.28/hcrl-1.1.28-001.pending.md) after reviewing the [committed-predecessor reconstruction and proposal](../../after/committed-predecessor-reconstruction/proposed-incorporation.md). The current release is Architecture 1.1.27. The operative instruction follows.

````text
```
# Codex Task — Architecture 1.1.28/001

## Authorised decision

The Solution Architect approves the source-integrity correction proposed for DR-8 and DR-10.

### Required actions

1. Retrieve the exact original `DRP-Topic-and-TopicMask.Final.003.md` bytes from Git commit `46a08484e5c824b870fecda59b943ba37a241e2b`.

2. Verify SHA-256:
   `3902908dbffec9b35c15f3d31bf05b9b3a3e885dabecc71780c51fe4d9886043`

3. Retain those bytes at:

   `enterprise-architecture/design/evidence/1.1.28/001/before/accepted-input/DRP-Topic-and-TopicMask.Final.003.md`

4. Adjust only the seven proposed `retainedAt` references to identify the retained source.

5. Preserve the existing Final.003 document, including its separately accepted Software HCRL 010 addendum.

6. Record the approved source-integrity disposition in HCRL 1.1.28/001.

7. Record the accepted verification qualifications:
   - Strict Archi transport differences are previously characterised.
   - The broader tooling suite timed out.
   - The inherited identity diagnostic failure is unchanged from the accepted predecessor.
   - The ArchUnit retirement and historical zero-test qualification remain governed by 1.1.27.

8. Include the recovered historical Task timestamps as supplementary provenance evidence without rewriting the original Task records.

## Boundaries

This authorisation covers the **retained-source correction and recording its disposition**.

Do not yet apply the DR-8 or DR-9 Continuum/Praxis changes, advance the architecture release, publish, complete the HCRL, or perform Git operations.

## Deliverable

Return the updated HCRL, retained-source evidence, exact seven-reference correction and validation results.

Stop at Solution Architect review.
```
````
