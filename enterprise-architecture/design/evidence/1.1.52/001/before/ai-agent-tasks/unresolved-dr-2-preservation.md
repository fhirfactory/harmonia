<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

Task-Issued-At: UNRESOLVED

# Codex · Architecture 1.1.52/001 · DR-2

Solution Architect disposition of [DR-2](../../../../../review/1.1.52/hcrl-1.1.52-001.pending.md#dr-2). The interaction supplies no attributable instruction-entry timestamp. The event and filename prefix remain unresolved under DR-4.

~~~~~
## Architecture 1.1.52/001 — DR-2 Solution Architect Decision

**ACCEPT WITH QUALIFICATIONS — Option A**, including all thirteen proposed qualifications and the following additional qualifications.

### 14. Continuing dependency preservation responsibility

Where multiple releases or engineering activities rely upon the same preserved dependency material, retirement, replacement or supersession of one relying release shall not extinguish preservation obligations arising from another.

Preservation shall continue for as long as any applicable verification, review, recovery, historical reproducibility or release-substantiation obligation remains.

Apply this principle to applicable direct and transitive dependencies.

Permit shared preserved material and stable references where exact correspondence, integrity and continued retrievability are established.

Do not require physical duplication solely because multiple releases rely upon the same material.

### 15. Dependency suitability and acceptance limitations

Acceptance of a relying release shall explicitly consider known dependency deficiencies and their impact upon its own acceptance criteria.

Distinguish:

- **Acceptance standing:** Whether the dependency satisfies its own applicable release obligations.
- **Preservation standing:** Whether the dependency material must remain retrievable to substantiate a continuing claim.
- **Dependency suitability:** Whether the dependency is suitable for the intended use within the relying release.

Independent release acceptance shall not bypass applicable security, architectural conformance, evidence integrity or verification obligations.

A Paradeigma release may legitimately rely upon a Harmonia Software engineering candidate with demonstrated production deficiencies, provided those deficiencies do not prevent Paradeigma from satisfying its own acceptance obligations.

For example, correctly exercising, observing and reporting a production recovery deficiency may satisfy Paradeigma verification requirements. A production observation deficiency that prevents reliable establishment of mandatory Paradeigma evidence may instead block Paradeigma acceptance.

Preserve explicit assessment of such distinctions within applicable verification and acceptance evidence.

### Governing position

Historical preservation follows the release claim that requires the evidence.

Acceptance authority remains with the release stream responsible for the dependency.

Dependency suitability is assessed against the obligations of the relying release.

Verified preservation and retrievability are mandatory; physical duplication is not.

### Consequential amendments

Incorporate the accepted qualifications into the proposed normative amendments to Architecture Change Provenance and Software Development Praxis.

Preserve existing pre-release preservation boundaries for material supporting no continuing obligation.

Retain all previously accepted DR-1 qualifications and Architecture predecessor reconciliation requirements.

### Authority boundary

This direction authorises decision recording and consequential proposal amendments only.

No normative application, implementation, dependency replacement, live execution, release acceptance, formal HCRL closure or Git operations are authorised.

Record DR-2 and present DR-3 — Verification, dispatch and closure — for Solution Architect adjudication.
~~~~~
