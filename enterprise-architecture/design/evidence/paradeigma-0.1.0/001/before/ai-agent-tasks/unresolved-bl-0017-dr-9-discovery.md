<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

Task-Issued-At: UNRESOLVED

# Codex · BL-0017 · paradeigma-0.1.0/001 · DR-9

Solution Architect response to [DR-9](../../../../../review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md#dr-9) Option A under the [limited planning exception](unresolved-bl-0017-establishment.md). The original proposal to investigate distinct selection semantics in qualification 6 is superseded by the instruction below. DR-15 applies to the unavailable instruction-entry time and prefix.

~~~~~
## DR-9 — Solution Architect Decision

**ACCEPT WITH QUALIFICATIONS — Option A**, with qualification 6 amended as follows.

The existing Concept, Role and Instance Topic semantics are sufficient. No additional identity construct or alternative discovery contract is required.

Paradeigma subsystems have individually distinguished Concept and Role Topics, for example:

- `Paradeigma.MeshTest.JVM.Subsystem-One`
- `Paradeigma.MeshTest.JVM.Subsystem-Two`

Each runtime occurrence has its own Instance Topic.

Consequently, the purported ambiguity between Role-based provider selection and specifically intended Paradeigma subsystem resolution does not arise when the existing identity model is correctly applied.

The existing discovery contract remains appropriate:

`Topic resolveEndpointInstance(Topic domain, Topic role);`

Establish equivalent production discovery capabilities for Python Mesh participants through the authenticated Mesh infrastructure.

Preserve the remaining eleven qualifications, including transport transparency, placement transparency, current eligibility, security and verification independence.

Do not introduce additional identity constructs, alternative discovery semantics or Paradeigma-specific discovery mechanisms.

Record the deficiency as a missing production Python Mesh discovery capability, rather than a deficiency in the architectural identity model.

Retain all applicable production engineering authorisation, dependency replacement and verification gates.

No implementation or Git operations are authorised.

Record the decision and present the next outstanding Design Decision.
~~~~~
