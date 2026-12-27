<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

Task-Issued-At: UNRESOLVED

# Architecture 1.1.51/001 · Solution Architect direction

[Transition and governance review](../../../../../review/1.1.51/hcrl-1.1.51-001.pending.md#dr-2-02). No attributable instruction-entry time is available. Preserve the unresolved event and filename prefix for recovery and DR-3.

~~~~~
## Solution Architect Direction — Pre-0.1.0 Engineering Evolution

Until Harmonia 0.1.0, Harmonia is an evolving engineering solution without a legacy operational population.

### Governing principle

**Provenance is mandatory. Historical compatibility and reconciliation are not.**

Once an architectural strategy has been accepted, superseded architectural descriptions, implementation constructs, test specifications and engineering artefacts may be removed, replaced or regenerated in their entirety.

There is no requirement to incrementally reconcile superseded constructs with their replacements.

### Required obligations

- Preserve attributable architectural decision provenance.
- Preserve applicable historical acceptance and verification evidence.
- Establish a coherent architecture reflecting the accepted strategy.
- Implement that architecture.
- Verify the resulting integrated solution against its current requirements.

### Remove unnecessary engineering obligations

Do not undertake historical compatibility investigations, legacy support design, migration planning, transitional coexistence design or reconciliation exercises solely because an earlier Harmonia engineering construct existed.

Do not treat superseded architectural decisions, implementation behaviour or test expectations as continuing requirements.

Applicable external standards, current security requirements and explicitly retained architectural obligations remain binding.

### Immediate application

Reconsider DR-2.02 in accordance with this direction.

The accepted InformationUnit and Element identification strategy is to replace the superseded identification model, not coexist with it.

Prepare the necessary normative governance amendment establishing this principle across Architecture Governance, Software Development Praxis and applicable agent instructions.

Keep the amendment concise. Do not introduce a new governance framework or elaborate exception-management process.

Preserve existing provenance and historical release evidence obligations.

Present the revised DR-2.02 disposition and proposed governance amendment for Solution Architect approval.

No implementation, normative application, historical evidence destruction or Git operations are authorised by this instruction.
~~~~~
